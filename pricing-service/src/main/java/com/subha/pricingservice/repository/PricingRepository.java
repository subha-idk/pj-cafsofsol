package com.subha.pricingservice.repository;

import com.subha.pricingservice.model.PriceEntry;
import org.springframework.stereotype.Repository;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class PricingRepository {
    private final Map<String, List<PriceEntry>> priceData = new ConcurrentHashMap<>();

    public void loadPriceEntries(List<PriceEntry> entries) {
        priceData.clear();
        for (PriceEntry entry : entries) {
            priceData.computeIfAbsent(entry.getSkuId(), k -> new ArrayList<>()).add(entry);
        }
    }

    public List<PriceEntry> findBySkuId(String skuId) {
        return priceData.getOrDefault(skuId, Collections.emptyList());
    }

    public void clear() {
        priceData.clear();
    }

    public int getTotalEntries() {
        return priceData.values().stream().mapToInt(List::size).sum();
    }
}
