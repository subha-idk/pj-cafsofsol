package com.subha.pricingservice.service;

import com.subha.pricingservice.model.PriceEntry;
import com.subha.pricingservice.repository.PricingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.time.LocalTime;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Test class to verify the "Shortest Window Wins" business rule
 *
 * Business Rule: If multiple price windows are valid for a SKU at a given time,
 * the system shall apply the price from the most specific (shortest-duration) time window.
 *
 * Test Data for SKU u00006541:
 * - Window 1: 10:00 - 10:15 (15 minutes) → Price: 101
 * - Window 2: 10:05 - 10:10 (5 minutes)  → Price: 99 (SHORTER)
 */
@SpringBootTest
@DisplayName("Shortest Window Business Rule Tests")
class ShortestWindowTest {

    @Autowired
    private PricingService pricingService;

    @Autowired
    private PricingRepository repository;

    @BeforeEach
    void setUp() {
        // Setup test data: SKU u00006541 with two overlapping windows
        PriceEntry longWindow = new PriceEntry("u00006541",
                LocalTime.of(10, 0), LocalTime.of(10, 15), 101);  // 15 min

        PriceEntry shortWindow = new PriceEntry("u00006541",
                LocalTime.of(10, 5), LocalTime.of(10, 10), 99);   // 5 min (SHORTER)

        repository.loadPriceEntries(Arrays.asList(longWindow, shortWindow));
    }

    @Test
    @DisplayName("At 10:00 - Only long window active → Returns 101")
    void testTime_10_00_OnlyLongWindowActive() {
        String price = pricingService.getPrice("u00006541", "10:00");
        assertEquals("101", price, "Only the 15-min window is active at 10:00");
    }

    @Test
    @DisplayName("At 10:04 - Only long window active → Returns 101")
    void testTime_10_04_OnlyLongWindowActive() {
        String price = pricingService.getPrice("u00006541", "10:04");
        assertEquals("101", price, "Only the 15-min window is active at 10:04");
    }

    @Test
    @DisplayName("At 10:05 - BOTH windows active → Shortest wins → Returns 99")
    void testTime_10_05_BothWindowsActive_ShortestWins() {
        String price = pricingService.getPrice("u00006541", "10:05");
        assertEquals("99", price,
                "Both windows active: 15-min (101) and 5-min (99). Shortest (5-min) should win.");
    }

    @Test
    @DisplayName("At 10:06 - BOTH windows active → Shortest wins → Returns 99")
    void testTime_10_06_BothWindowsActive_ShortestWins() {
        String price = pricingService.getPrice("u00006541", "10:06");
        assertEquals("99", price, "Shortest window (5-min) wins at 10:06");
    }

    @Test
    @DisplayName("At 10:07 - BOTH windows active → Shortest wins → Returns 99")
    void testTime_10_07_BothWindowsActive_ShortestWins() {
        String price = pricingService.getPrice("u00006541", "10:07");
        assertEquals("99", price, "Shortest window (5-min) wins at 10:07");
    }

    @Test
    @DisplayName("At 10:09 - BOTH windows active → Shortest wins → Returns 99")
    void testTime_10_09_BothWindowsActive_ShortestWins() {
        String price = pricingService.getPrice("u00006541", "10:09");
        assertEquals("99", price, "Shortest window (5-min) wins at 10:09");
    }

    @Test
    @DisplayName("At 10:10 - Short window ended, only long window active → Returns 101")
    void testTime_10_10_OnlyLongWindowActive() {
        String price = pricingService.getPrice("u00006541", "10:10");
        assertEquals("101", price,
                "Short window ended at 10:10 (exclusive), only 15-min window remains");
    }

    @Test
    @DisplayName("At 10:12 - Only long window active → Returns 101")
    void testTime_10_12_OnlyLongWindowActive() {
        String price = pricingService.getPrice("u00006541", "10:12");
        assertEquals("101", price, "Only the 15-min window is active at 10:12");
    }

    @Test
    @DisplayName("At 10:15 - No windows active → Returns NOT SET")
    void testTime_10_15_NoWindowsActive() {
        String price = pricingService.getPrice("u00006541", "10:15");
        assertEquals("NOT SET", price, "All windows ended by 10:15");
    }

    @Test
    @DisplayName("At 9:59 - No windows active → Returns NOT SET")
    void testTime_09_59_NoWindowsActive() {
        String price = pricingService.getPrice("u00006541", "9:59");
        assertEquals("NOT SET", price, "Before any window starts");
    }

    @Test
    @DisplayName("Window duration calculation - Verify shortest identification")
    void testWindowDurationCalculation() {
        PriceEntry longWindow = new PriceEntry("test",
                LocalTime.of(10, 0), LocalTime.of(10, 15), 101);

        PriceEntry shortWindow = new PriceEntry("test",
                LocalTime.of(10, 5), LocalTime.of(10, 10), 99);

        assertEquals(15, longWindow.getWindowDurationMinutes(),
                "Long window should be 15 minutes");
        assertEquals(5, shortWindow.getWindowDurationMinutes(),
                "Short window should be 5 minutes");

        // Verify comparison
        assert shortWindow.getWindowDurationMinutes() < longWindow.getWindowDurationMinutes()
                : "Short window should have smaller duration";
    }
}
