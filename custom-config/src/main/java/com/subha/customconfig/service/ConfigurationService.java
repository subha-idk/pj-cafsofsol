package com.subha.customconfig.service;

import com.subha.customconfig.dto.ConfigSectionDTO;
import com.subha.customconfig.loader.ConfigurationLoader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.Optional;
import java.util.Set;

@Slf4j
@Service
@RequiredArgsConstructor
public class ConfigurationService {

    private final ConfigurationLoader configurationLoader;

    /**
     * Retrieves configuration for a specific section
     * @param sectionName Name of the section
     * @return Optional containing ConfigSectionDTO if found
     */
    public Optional<ConfigSectionDTO> getConfigurationBySection(String sectionName) {
        log.debug("Fetching configuration for section: {}", sectionName);

        Map<String, Object> properties = configurationLoader.getSection(sectionName);

        if (properties == null) {
            log.warn("Section not found: {}", sectionName);
            return Optional.empty();
        }

        ConfigSectionDTO dto = ConfigSectionDTO.builder()
                .sectionName(sectionName)
                .properties(properties)
                .build();

        return Optional.of(dto);
    }

    /**
     * Gets all available section names
     * @return Set of section names
     */
    public Set<String> getAllSectionNames() {
        return configurationLoader.getAllSections();
    }

    /**
     * Loads configuration from file path
     * @param filePath Path to configuration file
     * @return true if successful, false otherwise
     */
    public boolean loadConfigurationFromFile(String filePath) {
        return configurationLoader.loadConfiguration(filePath);
    }
}
