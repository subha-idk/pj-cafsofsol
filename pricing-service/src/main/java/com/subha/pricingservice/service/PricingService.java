package com.subha.pricingservice.service;

import com.subha.pricingservice.model.PriceEntry;
import com.subha.pricingservice.repository.PricingRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;

@Service
public class PricingService {
    private final PricingRepository repository;
    private static final DateTimeFormatter TIME_FORMATTER = DateTimeFormatter.ofPattern("H:mm");

    public PricingService(PricingRepository repository) {
        this.repository = repository;
    }

    public void loadPricingData(MultipartFile file) throws Exception {
        List<PriceEntry> entries = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new InputStreamReader(file.getInputStream()))) {
            String line;
            boolean firstLine = true;

            while ((line = reader.readLine()) != null) {
                if (firstLine) {
                    firstLine = false;
                    continue; // Skip header
                }

                String[] parts = line.split("\t");
                if (parts.length == 4) {
                    String skuId = parts[0].trim();
                    LocalTime startTime = LocalTime.parse(parts[1].trim(), TIME_FORMATTER);
                    LocalTime endTime = LocalTime.parse(parts[2].trim(), TIME_FORMATTER);
                    int price = Integer.parseInt(parts[3].trim());

                    entries.add(new PriceEntry(skuId, startTime, endTime, price));
                }
            }
        }

        repository.loadPriceEntries(entries);
    }

    public String getPrice(String skuId, String timeStr) {
        List<PriceEntry> entries = repository.findBySkuId(skuId);

        if (entries.isEmpty()) {
            return "NOT SET";
        }

        if (timeStr == null || timeStr.isEmpty()) {
            // Return first available price if no time specified
            return String.valueOf(entries.get(0).getPrice());
        }

        LocalTime queryTime = LocalTime.parse(timeStr, TIME_FORMATTER);

        Optional<PriceEntry> activeEntry = entries.stream()
                .filter(entry -> entry.isActiveAt(queryTime))
                .min(Comparator.comparingLong(PriceEntry::getWindowDurationMinutes));

        return activeEntry.map(entry -> String.valueOf(entry.getPrice()))
                .orElse("NOT SET");
    }
}
