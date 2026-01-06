package com.subha.customconfig.loader;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.test.web.servlet.MockMvc;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

class ConfigurationLoaderTest {
//    @Autowired
//    private MockMvc mockMvc;

    private ConfigurationLoader configurationLoader;

    @TempDir
    Path tempDir;

    @BeforeEach
    void setUp() {
        configurationLoader = new ConfigurationLoader();
    }

    @Test
    void testLoadConfiguration_Success() throws IOException {
        // Given
        String configContent = """
                '''' START '''''
                Gateway
                endpoint = https://xyz.in
                certurl = https://cloud.internalportal.com
                download loc = /home/user/temp
                CXO
                endpont = http://internal.cxo.com
                redirect url =\s
                broker = http://cxobroker.in
                topic = test_cxo_topic, test_cxo_topic_1\s
                Order Service
                broker = https://orbroker.in
                topic = test_os_topic_1, test_os_topic_2
                '''' END ''''
                """;

        Path configFile = createTempConfigFile(configContent);

        // When
        boolean result = configurationLoader.loadConfiguration(configFile.toString());

        // Then
        assertTrue(result);
        assertTrue(configurationLoader.hasSection("Gateway"));
        assertTrue(configurationLoader.hasSection("CXO"));
        assertTrue(configurationLoader.hasSection("Order Service"));
    }

    @Test
    void testGetSection_Gateway() throws IOException {
        // Given
        String configContent = """
                Gateway
                endpoint = https://xyz.in
                certurl = https://cloud.internalportal.com
                download loc = /home/user/temp
                """;

        Path configFile = createTempConfigFile(configContent);
        configurationLoader.loadConfiguration(configFile.toString());

        // When
        Map<String, Object> section = configurationLoader.getSection("Gateway");

        // Then
        assertNotNull(section);
        assertEquals("https://xyz.in", section.get("endpoint"));
        assertEquals("https://cloud.internalportal.com", section.get("certurl"));
        assertEquals("/home/user/temp", section.get("download loc"));
    }

    @Test
    void testGetSection_WithMultipleValues() throws IOException {
        // Given
        String configContent = """
                Order Service
                broker = https://orbroker.in
                topic = test_os_topic_1, test_os_topic_2
                """;

        Path configFile = createTempConfigFile(configContent);
        configurationLoader.loadConfiguration(configFile.toString());

        // When
        Map<String, Object> section = configurationLoader.getSection("Order Service");

        // Then
        assertNotNull(section);
        assertEquals("https://orbroker.in", section.get("broker"));

        @SuppressWarnings("unchecked")
        List<String> topics = (List<String>) section.get("topic");
        assertEquals(2, topics.size());
        assertTrue(topics.contains("test_os_topic_1"));
        assertTrue(topics.contains("test_os_topic_2"));
    }

    @Test
    void testGetSection_NotFound() {
        // When
        Map<String, Object> section = configurationLoader.getSection("NonExistent");

        // Then
        assertNull(section);
    }

    @Test
    void testGetAllSections() throws IOException {
        // Given
        String configContent = """
                Gateway
                endpoint = https://xyz.in
                CXO
                broker = http://cxobroker.in
                Order Service
                broker = https://orbroker.in
                """;

        Path configFile = createTempConfigFile(configContent);
        configurationLoader.loadConfiguration(configFile.toString());

        // When
        Set<String> sections = configurationLoader.getAllSections();

        // Then
        assertEquals(3, sections.size());
        assertTrue(sections.contains("Gateway"));
        assertTrue(sections.contains("CXO"));
        assertTrue(sections.contains("Order Service"));
    }

    @Test
    void testHasSection() throws IOException {
        // Given
        String configContent = """
                Gateway
                endpoint = https://xyz.in
                """;

        Path configFile = createTempConfigFile(configContent);
        configurationLoader.loadConfiguration(configFile.toString());

        // When & Then
        assertTrue(configurationLoader.hasSection("Gateway"));
        assertFalse(configurationLoader.hasSection("NonExistent"));
    }

    @Test
    void testClearConfiguration() throws IOException {
        // Given
        String configContent = """
                Gateway
                endpoint = https://xyz.in
                """;

        Path configFile = createTempConfigFile(configContent);
        configurationLoader.loadConfiguration(configFile.toString());

        // When
        configurationLoader.clearConfiguration();

        // Then
        assertFalse(configurationLoader.hasSection("Gateway"));
        assertTrue(configurationLoader.getAllSections().isEmpty());
    }

    @Test
    void testLoadConfiguration_FileNotFound() {
        // When
        boolean result = configurationLoader.loadConfiguration("/non/existent/path.txt");

        // Then
        assertFalse(result);
    }

    @Test
    void testLoadConfiguration_WithEmptyValues() throws IOException {
        // Given
        String configContent = """
                CXO
                endpont = http://internal.cxo.com
                redirect url =\s
                """;

        Path configFile = createTempConfigFile(configContent);
        configurationLoader.loadConfiguration(configFile.toString());

        // When
        Map<String, Object> section = configurationLoader.getSection("CXO");

        // Then
        assertNotNull(section);
        assertEquals("http://internal.cxo.com", section.get("endpont"));
        assertEquals("", section.get("redirect url"));
    }

    @Test
    void testLoadConfiguration_MultipleSections() throws IOException {
        // Given
        String configContent = """
                Gateway
                endpoint = https://xyz.in
                CXO
                broker = http://cxobroker.in
                topic = test_cxo_topic, test_cxo_topic_1
                Order Service
                broker = https://orbroker.in
                topic = test_os_topic_1, test_os_topic_2
                """;

        Path configFile = createTempConfigFile(configContent);

        // When
        configurationLoader.loadConfiguration(configFile.toString());

        // Then
        Map<String, Object> gateway = configurationLoader.getSection("Gateway");
        Map<String, Object> cxo = configurationLoader.getSection("CXO");
        Map<String, Object> orderService = configurationLoader.getSection("Order Service");

        assertNotNull(gateway);
        assertNotNull(cxo);
        assertNotNull(orderService);

        assertEquals("https://xyz.in", gateway.get("endpoint"));
        assertEquals("http://cxobroker.in", cxo.get("broker"));
        assertEquals("https://orbroker.in", orderService.get("broker"));
    }

    private Path createTempConfigFile(String content) throws IOException {
        Path file = tempDir.resolve("config.txt");
        Files.writeString(file, content);
        return file;
    }
}
