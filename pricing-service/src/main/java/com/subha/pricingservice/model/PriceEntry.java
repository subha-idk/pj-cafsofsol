package com.subha.pricingservice.model;

import java.time.LocalTime;

public class PriceEntry {
    private String skuId;
    private LocalTime startTime;
    private LocalTime endTime;
    private int price;

    public PriceEntry(String skuId, LocalTime startTime, LocalTime endTime, int price) {
        this.skuId = skuId;
        this.startTime = startTime;
        this.endTime = endTime;
        this.price = price;
    }

    public String getSkuId() {
        return skuId;
    }

    public LocalTime getStartTime() {
        return startTime;
    }

    public LocalTime getEndTime() {
        return endTime;
    }

    public int getPrice() {
        return price;
    }

    public boolean isActiveAt(LocalTime time) {
        return !time.isBefore(startTime) && time.isBefore(endTime);
    }

    public long getWindowDurationMinutes() {
        return java.time.Duration.between(startTime, endTime).toMinutes();
    }
}
