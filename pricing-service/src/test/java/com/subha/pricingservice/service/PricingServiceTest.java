package com.subha.pricingservice.service;

import com.subha.pricingservice.model.PriceEntry;
import com.subha.pricingservice.repository.PricingRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockMultipartFile;

import java.time.LocalTime;
import java.util.Arrays;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PricingServiceTest {
    private PricingService pricingService;
    private PricingRepository repository;

    @BeforeEach
    void setUp() {
        repository = mock(PricingRepository.class);
        pricingService = new PricingService(repository);
    }

    @Test
    void testLoadPricingData_Success() throws Exception {
        String tsvContent = "SkuID\tStartTime\tEndTime\tPrice\n" +
                "u00006541\t10:00\t10:15\t101\n" +
                "i00006111\t10:02\t10:05\t100\n";

        MockMultipartFile file = new MockMultipartFile(
                "file", "pricing.tsv", "text/tab-separated-values", tsvContent.getBytes());

        pricingService.loadPricingData(file);

        verify(repository, times(1)).loadPriceEntries(anyList());
    }

    @Test
    void testGetPrice_NoTimeProvided_ReturnsFirstPrice() {
        PriceEntry entry = new PriceEntry("u00006541", LocalTime.of(10, 0), LocalTime.of(10, 15), 101);
        when(repository.findBySkuId("u00006541")).thenReturn(Collections.singletonList(entry));

        String price = pricingService.getPrice("u00006541", null);

        assertEquals("101", price);
    }

    @Test
    void testGetPrice_TimeBeforeWindow_ReturnsNotSet() {
        PriceEntry entry = new PriceEntry("u00006541", LocalTime.of(10, 0), LocalTime.of(10, 15), 101);
        when(repository.findBySkuId("u00006541")).thenReturn(Collections.singletonList(entry));

        String price = pricingService.getPrice("u00006541", "9:55");

        assertEquals("NOT SET", price);
    }

    @Test
    void testGetPrice_TimeWithinWindow_ReturnsPrice() {
        PriceEntry entry = new PriceEntry("u00006541", LocalTime.of(10, 0), LocalTime.of(10, 15), 101);
        when(repository.findBySkuId("u00006541")).thenReturn(Collections.singletonList(entry));

        String price = pricingService.getPrice("u00006541", "10:03");

        assertEquals("101", price);
    }

    @Test
    void testGetPrice_MultipleWindows_ReturnsShortestWindow() {
        // Window 1: 10:00-10:15 (15 min) → Price 101
        // Window 2: 10:05-10:10 (5 min)  → Price 99 (SHORTER - should win)
        PriceEntry entry1 = new PriceEntry("u00006541", LocalTime.of(10, 0), LocalTime.of(10, 15), 101);
        PriceEntry entry2 = new PriceEntry("u00006541", LocalTime.of(10, 5), LocalTime.of(10, 10), 99);

        when(repository.findBySkuId("u00006541")).thenReturn(Arrays.asList(entry1, entry2));

        String price = pricingService.getPrice("u00006541", "10:05");

        assertEquals("99", price); // Shortest window wins: 5 min (99) vs 15 min (101)
    }

    @Test
    void testGetPrice_MultipleWindows_At10_07_ReturnsShortestWindow() {
        // At 10:07, both windows still active
        PriceEntry entry1 = new PriceEntry("u00006541", LocalTime.of(10, 0), LocalTime.of(10, 15), 101);
        PriceEntry entry2 = new PriceEntry("u00006541", LocalTime.of(10, 5), LocalTime.of(10, 10), 99);

        when(repository.findBySkuId("u00006541")).thenReturn(Arrays.asList(entry1, entry2));

        String price = pricingService.getPrice("u00006541", "10:07");

        assertEquals("99", price); // Still shortest window (5 min)
    }

    @Test
    void testGetPrice_MultipleWindows_After_ShortWindow_ReturnsLongWindow() {
        // At 10:12, only the longer window (10:00-10:15) is still active
        PriceEntry entry1 = new PriceEntry("u00006541", LocalTime.of(10, 0), LocalTime.of(10, 15), 101);
        PriceEntry entry2 = new PriceEntry("u00006541", LocalTime.of(10, 5), LocalTime.of(10, 10), 99);

        when(repository.findBySkuId("u00006541")).thenReturn(Arrays.asList(entry1, entry2));

        String price = pricingService.getPrice("u00006541", "10:12");

        assertEquals("101", price); // Only long window active now
    }

    @Test
    void testGetPrice_SkuNotFound_ReturnsNotSet() {
        when(repository.findBySkuId("unknown")).thenReturn(Collections.emptyList());

        String price = pricingService.getPrice("unknown", "10:00");

        assertEquals("NOT SET", price);
    }

    @Test
    void testGetPrice_TimeAfterWindow_ReturnsNotSet() {
        PriceEntry entry = new PriceEntry("u00006541", LocalTime.of(10, 0), LocalTime.of(10, 15), 101);
        when(repository.findBySkuId("u00006541")).thenReturn(Collections.singletonList(entry));

        String price = pricingService.getPrice("u00006541", "10:20");

        assertEquals("NOT SET", price);
    }

    @Test
    void testGetPrice_ExactStartTime_ReturnsPrice() {
        PriceEntry entry = new PriceEntry("u00006541", LocalTime.of(10, 0), LocalTime.of(10, 15), 101);
        when(repository.findBySkuId("u00006541")).thenReturn(Collections.singletonList(entry));

        String price = pricingService.getPrice("u00006541", "10:00");

        assertEquals("101", price);
    }

    @Test
    void testGetPrice_ExactEndTime_ReturnsNotSet() {
        PriceEntry entry = new PriceEntry("u00006541", LocalTime.of(10, 0), LocalTime.of(10, 15), 101);
        when(repository.findBySkuId("u00006541")).thenReturn(Collections.singletonList(entry));

        String price = pricingService.getPrice("u00006541", "10:15");

        assertEquals("NOT SET", price); // End time is exclusive
    }
}