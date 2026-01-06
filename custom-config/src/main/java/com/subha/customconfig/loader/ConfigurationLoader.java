package com.subha.customconfig.loader;

import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.ClassPathResource;
import org.springframework.stereotype.Component;

import java.io.*;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Component
public class ConfigurationLoader {

    private final Map<String, Map<String, Object>> configStore = new ConcurrentHashMap<>();

    /**
     * Loads configuration from the specified file path and stores it in memory
     * @param filePath Path to the configuration file
     * @return true if loading was successful, false otherwise
     */
    public boolean loadConfiguration(String filePath) {
        log.info("Loading configuration from: {}", filePath);
        configStore.clear();

        try (BufferedReader reader =
                     new BufferedReader(new InputStreamReader(openStream(filePath)))) {

            String currentSection = null;
            Map<String, Object> currentProperties = null;
            String line;

            while ((line = reader.readLine()) != null) {
                line = line.trim();

                if (line.isEmpty() || line.startsWith("''''")) {
                    continue;
                }

                if (!line.contains("=")) {
                    if (currentSection != null && currentProperties != null) {
                        configStore.put(currentSection, currentProperties);
                    }
                    currentSection = line;
                    currentProperties = new LinkedHashMap<>();
                } else if (currentProperties != null) {
                    parseProperty(line, currentProperties);
                }
            }

            if (currentSection != null && currentProperties != null) {
                configStore.put(currentSection, currentProperties);
            }

            return true;

        } catch (Exception e) {
            log.error("Error loading configuration file: {}", filePath, e);
            return false;
        }
    }


    private InputStream openStream(String path) throws IOException {
        File file = new File(path);


        if (file.exists()) {
            log.debug("Loading configuration from filesystem: {}", path);
            return new FileInputStream(file);
        }


        log.debug("Loading configuration from classpath: {}", path);
        return new ClassPathResource(path).getInputStream();
    }


    /**
     * Parses a property line and adds it to the properties map
     */
    private void parseProperty(String line, Map<String, Object> properties) {
        String[] parts = line.split("=", 2);
        if (parts.length == 2) {
            String key = parts[0].trim();
            String value = parts[1].trim();

            // Check if value contains multiple items (comma-separated)
            if (value.contains(",")) {
                List<String> items = new ArrayList<>();
                for (String item : value.split(",")) {
                    String trimmed = item.trim();
                    if (!trimmed.isEmpty()) {
                        items.add(trimmed);
                    }
                }
                properties.put(key, items);
            } else {
                properties.put(key, value);
            }
        }
    }

    /**
     * Retrieves configuration for a specific section
     * @param sectionName Name of the section
     * @return Map of properties, or null if section not found
     */
    public Map<String, Object> getSection(String sectionName) {
        return configStore.get(sectionName);
    }

    /**
     * Gets all available section names
     * @return Set of section names
     */
    public Set<String> getAllSections() {
        return new HashSet<>(configStore.keySet());
    }

    /**
     * Checks if a section exists
     * @param sectionName Name of the section
     * @return true if section exists, false otherwise
     */
    public boolean hasSection(String sectionName) {
        return configStore.containsKey(sectionName);
    }

    /**
     * Clears all loaded configuration
     */
    public void clearConfiguration() {
        configStore.clear();
        log.info("Configuration cleared");
    }
}
