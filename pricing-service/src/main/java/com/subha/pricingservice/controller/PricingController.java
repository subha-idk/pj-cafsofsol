package com.subha.pricingservice.controller;

import com.subha.pricingservice.service.PricingService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/pricing")
public class PricingController {
    private final PricingService pricingService;

    public PricingController(PricingService pricingService) {
        this.pricingService = pricingService;
    }

    @PostMapping("/upload")
    public ResponseEntity<String> uploadPricingFile(@RequestParam("file") MultipartFile file) {
        try {
            if (file.isEmpty()) {
                return ResponseEntity.badRequest().body("File is empty");
            }

            if (!file.getOriginalFilename().endsWith(".tsv")) {
                return ResponseEntity.badRequest().body("Only TSV files are allowed");
            }

            pricingService.loadPricingData(file);
            return ResponseEntity.ok("Pricing data loaded successfully");
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Error loading file: " + e.getMessage());
        }
    }

    @GetMapping("/price")
    public ResponseEntity<String> getPrice(
            @RequestParam("skuid") String skuId,
            @RequestParam(value = "time", required = false) String time) {
        try {
            String price = pricingService.getPrice(skuId, time);
            return ResponseEntity.ok(price);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body("Invalid request: " + e.getMessage());
        }
    }
}