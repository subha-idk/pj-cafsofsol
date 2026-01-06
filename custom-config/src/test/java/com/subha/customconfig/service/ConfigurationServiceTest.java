package com.subha.customconfig.service;

import com.subha.customconfig.dto.ConfigSectionDTO;
import com.subha.customconfig.loader.ConfigurationLoader;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ConfigurationServiceTest {

    @Mock
    private ConfigurationLoader configurationLoader;

    @InjectMocks
    private ConfigurationService configurationService;

    private Map<String, Object> sampleProperties;

    @BeforeEach
    void setUp() {
        sampleProperties = new LinkedHashMap<>();
        sampleProperties.put("broker", "https://orbroker.in");
        sampleProperties.put("topic", Arrays.asList("test_os_topic_1", "test_os_topic_2"));
    }

    @Test
    void testGetConfigurationBySection_Found() {
        // Given
        String sectionName = "Order Service";
        when(configurationLoader.getSection(sectionName)).thenReturn(sampleProperties);

        // When
        Optional<ConfigSectionDTO> result = configurationService.getConfigurationBySection(sectionName);

        // Then
        assertTrue(result.isPresent());
        assertEquals(sectionName, result.get().getSectionName());
        assertEquals(sampleProperties, result.get().getProperties());
        verify(configurationLoader, times(1)).getSection(sectionName);
    }

    @Test
    void testGetConfigurationBySection_NotFound() {
        // Given
        String sectionName = "NonExistent";
        when(configurationLoader.getSection(sectionName)).thenReturn(null);

        // When
        Optional<ConfigSectionDTO> result = configurationService.getConfigurationBySection(sectionName);

        // Then
        assertFalse(result.isPresent());
        verify(configurationLoader, times(1)).getSection(sectionName);
    }

    @Test
    void testGetConfigurationBySection_Gateway() {
        // Given
        String sectionName = "Gateway";
        Map<String, Object> gatewayProps = new LinkedHashMap<>();
        gatewayProps.put("endpoint", "https://xyz.in");
        gatewayProps.put("certurl", "https://cloud.internalportal.com");
        gatewayProps.put("download loc", "/home/user/temp");

        when(configurationLoader.getSection(sectionName)).thenReturn(gatewayProps);

        // When
        Optional<ConfigSectionDTO> result = configurationService.getConfigurationBySection(sectionName);

        // Then
        assertTrue(result.isPresent());
        ConfigSectionDTO dto = result.get();
        assertEquals("Gateway", dto.getSectionName());
        assertEquals("https://xyz.in", dto.getProperties().get("endpoint"));
        assertEquals("https://cloud.internalportal.com", dto.getProperties().get("certurl"));
    }

    @Test
    void testGetAllSectionNames() {
        // Given
        Set<String> sections = new HashSet<>(Arrays.asList("Gateway", "CXO", "Order Service"));
        when(configurationLoader.getAllSections()).thenReturn(sections);

        // When
        Set<String> result = configurationService.getAllSectionNames();

        // Then
        assertEquals(3, result.size());
        assertTrue(result.contains("Gateway"));
        assertTrue(result.contains("CXO"));
        assertTrue(result.contains("Order Service"));
        verify(configurationLoader, times(1)).getAllSections();
    }

    @Test
    void testGetAllSectionNames_Empty() {
        // Given
        when(configurationLoader.getAllSections()).thenReturn(new HashSet<>());

        // When
        Set<String> result = configurationService.getAllSectionNames();

        // Then
        assertTrue(result.isEmpty());
        verify(configurationLoader, times(1)).getAllSections();
    }

    @Test
    void testLoadConfigurationFromFile_Success() {
        // Given
        String filePath = "/path/to/config.txt";
        when(configurationLoader.loadConfiguration(filePath)).thenReturn(true);

        // When
        boolean result = configurationService.loadConfigurationFromFile(filePath);

        // Then
        assertTrue(result);
        verify(configurationLoader, times(1)).loadConfiguration(filePath);
    }

    @Test
    void testLoadConfigurationFromFile_Failure() {
        // Given
        String filePath = "/invalid/path.txt";
        when(configurationLoader.loadConfiguration(filePath)).thenReturn(false);

        // When
        boolean result = configurationService.loadConfigurationFromFile(filePath);

        // Then
        assertFalse(result);
        verify(configurationLoader, times(1)).loadConfiguration(filePath);
    }

    @Test
    void testGetConfigurationBySection_WithListValues() {
        // Given
        String sectionName = "CXO";
        Map<String, Object> cxoProps = new LinkedHashMap<>();
        cxoProps.put("broker", "http://cxobroker.in");
        cxoProps.put("topic", Arrays.asList("test_cxo_topic", "test_cxo_topic_1"));

        when(configurationLoader.getSection(sectionName)).thenReturn(cxoProps);

        // When
        Optional<ConfigSectionDTO> result = configurationService.getConfigurationBySection(sectionName);

        // Then
        assertTrue(result.isPresent());
        ConfigSectionDTO dto = result.get();

        @SuppressWarnings("unchecked")
        List<String> topics = (List<String>) dto.getProperties().get("topic");

        assertEquals(2, topics.size());
        assertTrue(topics.contains("test_cxo_topic"));
        assertTrue(topics.contains("test_cxo_topic_1"));
    }
}