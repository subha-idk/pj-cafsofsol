package com.subha.customconfig.controller;

import com.subha.customconfig.dto.ConfigSectionDTO;
import com.subha.customconfig.service.ConfigurationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Set;

@Slf4j
@RestController
@RequestMapping("/api/config")
@RequiredArgsConstructor
public class ConfigurationController {

    private final ConfigurationService configurationService;

    /**
     * GET endpoint to retrieve configuration by section name
     * @param sectionName Name of the configuration section
     * @return ResponseEntity with ConfigSectionDTO or 404 if not found
     */
    @GetMapping("/section/{sectionName}")
    public ResponseEntity<ConfigSectionDTO> getConfigBySection(
            @PathVariable String sectionName) {

        log.info("Received request for section: {}", sectionName);

        return configurationService.getConfigurationBySection(sectionName)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * GET endpoint to retrieve configuration by section name as query param
     * @param sectionName Name of the configuration section
     * @return ResponseEntity with ConfigSectionDTO or 404 if not found
     */
    @GetMapping("/section")
    public ResponseEntity<ConfigSectionDTO> getConfigBySectionQueryParam(
            @RequestParam String sectionName) {

        log.info("Received request for section (query param): {}", sectionName);

        return configurationService.getConfigurationBySection(sectionName)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    /**
     * GET endpoint to retrieve all section names
     * @return Set of all section names
     */
    @GetMapping("/sections")
    public ResponseEntity<Set<String>> getAllSections() {
        log.info("Received request for all sections");
        return ResponseEntity.ok(configurationService.getAllSectionNames());
    }

    /**
     * POST endpoint to load configuration from file
     * @param filePath Path to the configuration file
     * @return ResponseEntity with success message
     */
    @PostMapping("/load")
    public ResponseEntity<String> loadConfiguration(@RequestParam String filePath) {
        log.info("Received request to load configuration from: {}", filePath);

        boolean success = configurationService.loadConfigurationFromFile(filePath);

        if (success) {
            return ResponseEntity.ok("Configuration loaded successfully");
        } else {
            return ResponseEntity.badRequest()
                    .body("Failed to load configuration from: " + filePath);
        }
    }
}