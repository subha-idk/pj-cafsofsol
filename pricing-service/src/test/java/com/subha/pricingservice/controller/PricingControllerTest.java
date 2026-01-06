package com.subha.pricingservice.controller;

import com.subha.pricingservice.service.PricingService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(PricingController.class)
class PricingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private PricingService pricingService;

    @Test
    void testUploadFile_Success() throws Exception {
        String content = "SkuID\tStartTime\tEndTime\tPrice\nu00006541\t10:00\t10:15\t101\n";
        MockMultipartFile file = new MockMultipartFile(
                "file", "pricing.tsv", "text/tab-separated-values", content.getBytes());

        doNothing().when(pricingService).loadPricingData(any());

        mockMvc.perform(multipart("/api/pricing/upload").file(file))
                .andExpect(status().isOk())
                .andExpect(content().string("Pricing data loaded successfully"));

        verify(pricingService, times(1)).loadPricingData(any());
    }

    @Test
    void testUploadFile_EmptyFile() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "pricing.tsv", "text/tab-separated-values", new byte[0]);

        mockMvc.perform(multipart("/api/pricing/upload").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("File is empty"));

        verify(pricingService, never()).loadPricingData(any());
    }

    @Test
    void testUploadFile_InvalidFileType() throws Exception {
        MockMultipartFile file = new MockMultipartFile(
                "file", "pricing.csv", "text/csv", "test".getBytes());

        mockMvc.perform(multipart("/api/pricing/upload").file(file))
                .andExpect(status().isBadRequest())
                .andExpect(content().string("Only TSV files are allowed"));

        verify(pricingService, never()).loadPricingData(any());
    }

    @Test
    void testGetPrice_WithTime_ReturnsPrice() throws Exception {
        when(pricingService.getPrice("u00006541", "10:03")).thenReturn("101");

        mockMvc.perform(get("/api/pricing/price")
                        .param("skuid", "u00006541")
                        .param("time", "10:03"))
                .andExpect(status().isOk())
                .andExpect(content().string("101"));

        verify(pricingService, times(1)).getPrice("u00006541", "10:03");
    }

    @Test
    void testGetPrice_WithoutTime_ReturnsPrice() throws Exception {
        when(pricingService.getPrice("u00006541", null)).thenReturn("101");

        mockMvc.perform(get("/api/pricing/price")
                        .param("skuid", "u00006541"))
                .andExpect(status().isOk())
                .andExpect(content().string("101"));

        verify(pricingService, times(1)).getPrice("u00006541", null);
    }

    @Test
    void testGetPrice_NoActiveWindow_ReturnsNotSet() throws Exception {
        when(pricingService.getPrice("u00006541", "9:55")).thenReturn("NOT SET");

        mockMvc.perform(get("/api/pricing/price")
                        .param("skuid", "u00006541")
                        .param("time", "9:55"))
                .andExpect(status().isOk())
                .andExpect(content().string("NOT SET"));
    }

    @Test
    void testGetPrice_MissingSkuId_ReturnsBadRequest() throws Exception {
        mockMvc.perform(get("/api/pricing/price")
                        .param("time", "10:00"))
                .andExpect(status().isBadRequest());

        verify(pricingService, never()).getPrice(any(), any());
    }

    @Test
    void testGetPrice_ServiceThrowsException_ReturnsBadRequest() throws Exception {
        when(pricingService.getPrice("u00006541", "invalid"))
                .thenThrow(new RuntimeException("Invalid time format"));

        mockMvc.perform(get("/api/pricing/price")
                        .param("skuid", "u00006541")
                        .param("time", "invalid"))
                .andExpect(status().isBadRequest())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Invalid request")));
    }
}
