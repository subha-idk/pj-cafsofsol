package com.subha.pricingservice;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
class PricingIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    private static final String TSV_DATA =
            "SkuID\tStartTime\tEndTime\tPrice\n" +
                    "u00006541\t10:00\t10:15\t101\n" +
                    "i00006111\t10:02\t10:05\t100\n" +
                    "u09099000\t10:00\t10:08\t5000\n" +
                    "t12182868\t10:00\t20:00\t87\n" +
                    "b98989000\t00:30\t7:00\t9128\n" +
                    "u00006541\t10:05\t10:10\t99\n" +
                    "t12182868\t14:00\t15:00\t92\n";

    @BeforeEach
    void setup() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "pricing.tsv", "text/tab-separated-values", TSV_DATA.getBytes());

        mockMvc.perform(multipart("/api/pricing/upload").file(file))
                .andExpect(status().isOk());
    }

    @Test
    void testScenario_u00006541_time_9_55_shouldReturn_NOT_SET() throws Exception {
        mockMvc.perform(get("/api/pricing/price")
                        .param("skuid", "u00006541")
                        .param("time", "9:55"))
                .andExpect(status().isOk())
                .andExpect(content().string("NOT SET"));
    }

    @Test
    void testScenario_u00006541_time_10_03_shouldReturn_101() throws Exception {
        mockMvc.perform(get("/api/pricing/price")
                        .param("skuid", "u00006541")
                        .param("time", "10:03"))
                .andExpect(status().isOk())
                .andExpect(content().string("101"));
    }

    @Test
    void testScenario_u00006541_time_10_05_shouldReturn_99() throws Exception {
        // At 10:05, two windows are active:
        // Window 1: 10:00-10:15 (15 min) → Price 101
        // Window 2: 10:05-10:10 (5 min)  → Price 99 (SHORTEST - should win)
        mockMvc.perform(get("/api/pricing/price")
                        .param("skuid", "u00006541")
                        .param("time", "10:05"))
                .andExpect(status().isOk())
                .andExpect(content().string("99"));
    }

    @Test
    void testScenario_u00006541_time_10_07_shouldReturn_99() throws Exception {
        // At 10:07, both windows still active, shortest wins
        mockMvc.perform(get("/api/pricing/price")
                        .param("skuid", "u00006541")
                        .param("time", "10:07"))
                .andExpect(status().isOk())
                .andExpect(content().string("99"));
    }

    @Test
    void testScenario_u00006541_time_10_12_shouldReturn_101() throws Exception {
        // At 10:12, only the longer window (10:00-10:15) is active
        // The shorter window (10:05-10:10) has ended
        mockMvc.perform(get("/api/pricing/price")
                        .param("skuid", "u00006541")
                        .param("time", "10:12"))
                .andExpect(status().isOk())
                .andExpect(content().string("101"));
    }

    @Test
    void testScenario_i00006111_time_10_03_shouldReturn_100() throws Exception {
        mockMvc.perform(get("/api/pricing/price")
                        .param("skuid", "i00006111")
                        .param("time", "10:03"))
                .andExpect(status().isOk())
                .andExpect(content().string("100"));
    }

    @Test
    void testScenario_t12182868_time_14_30_shouldReturn_92() throws Exception {
        // At 14:30, two windows are active:
        // 10:00-20:00 (87) - 10 hours
        // 14:00-15:00 (92) - 1 hour (shortest wins)
        mockMvc.perform(get("/api/pricing/price")
                        .param("skuid", "t12182868")
                        .param("time", "14:30"))
                .andExpect(status().isOk())
                .andExpect(content().string("92"));
    }

    @Test
    void testScenario_b98989000_time_5_00_shouldReturn_9128() throws Exception {
        mockMvc.perform(get("/api/pricing/price")
                        .param("skuid", "b98989000")
                        .param("time", "5:00"))
                .andExpect(status().isOk())
                .andExpect(content().string("9128"));
    }

    @Test
    void testScenario_unknownSku_shouldReturn_NOT_SET() throws Exception {
        mockMvc.perform(get("/api/pricing/price")
                        .param("skuid", "unknown123")
                        .param("time", "10:00"))
                .andExpect(status().isOk())
                .andExpect(content().string("NOT SET"));
    }

    @Test
    void testScenario_noTime_shouldReturnFirstPrice() throws Exception {
        mockMvc.perform(get("/api/pricing/price")
                        .param("skuid", "u00006541"))
                .andExpect(status().isOk())
                .andExpect(content().string("101"));
    }

    @Test
    void testEdgeCase_exactStartTime_shouldBeInclusive() throws Exception {
        mockMvc.perform(get("/api/pricing/price")
                        .param("skuid", "u00006541")
                        .param("time", "10:00"))
                .andExpect(status().isOk())
                .andExpect(content().string("101"));
    }

    @Test
    void testEdgeCase_exactEndTime_shouldBeExclusive() throws Exception {
        // i00006111 window is 10:02-10:05, so at exactly 10:05 it should be NOT SET
        mockMvc.perform(get("/api/pricing/price")
                        .param("skuid", "i00006111")
                        .param("time", "10:05"))
                .andExpect(status().isOk())
                .andExpect(content().string("NOT SET")); // End time is exclusive
    }

    @Test
    void testEdgeCase_oneMinuteBeforeEndTime_shouldBeInclusive() throws Exception {
        // i00006111 window is 10:02-10:05, so at 10:04 it should return price
        mockMvc.perform(get("/api/pricing/price")
                        .param("skuid", "i00006111")
                        .param("time", "10:04"))
                .andExpect(status().isOk())
                .andExpect(content().string("100")); // Still within window
    }
}