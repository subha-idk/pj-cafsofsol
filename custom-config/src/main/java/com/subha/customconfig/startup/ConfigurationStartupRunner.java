package com.subha.customconfig.startup;

import com.subha.customconfig.loader.ConfigurationLoader;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class ConfigurationStartupRunner implements CommandLineRunner {

    private final ConfigurationLoader configurationLoader;

    @Value("${config.file.path:config.txt}")
    private String configFilePath;

    @Override
    public void run(String... args) {
        log.info("Starting Configuration Loader Service");

        if (configFilePath != null && !configFilePath.isEmpty()) {
            log.info("Loading configuration from: {}", configFilePath);

            boolean loaded = configurationLoader.loadConfiguration(configFilePath);

            if (loaded) {
                log.info("Configuration loaded successfully on startup");
            } else {
                log.warn("Failed to load configuration on startup. You can load it via API.");
            }
        }
    }
}
