package com.subha.customconfig.controller;

import com.subha.customconfig.dto.ConfigSectionDTO;
import com.subha.customconfig.service.ConfigurationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.*;

import static org.hamcrest.Matchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ConfigurationController.class)
class ConfigurationControllerTest {

        @Autowired
        private MockMvc mockMvc;

        @MockBean
        private ConfigurationService configurationService;

        @Test
        void testGetConfigBySection_PathVariable_Found() throws Exception {
                // Given
                String sectionName = "Order Service";
                Map<String, Object> properties = new LinkedHashMap<>();
                properties.put("broker", "https://orbroker.in");
                properties.put("topic", Arrays.asList("test_os_topic_1", "test_os_topic_2"));

                ConfigSectionDTO dto = ConfigSectionDTO.builder()
                                .sectionName(sectionName)
                                .properties(properties)
                                .build();

                when(configurationService.getConfigurationBySection(sectionName))
                                .thenReturn(Optional.of(dto));

                // When & Then
                mockMvc.perform(get("/api/config/section/{sectionName}", sectionName))
                                .andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$.sectionName").value(sectionName))
                                .andExpect(jsonPath("$.properties.broker").value("https://orbroker.in"))
                                .andExpect(jsonPath("$.properties.topic").isArray())
                                .andExpect(jsonPath("$.properties.topic", hasSize(2)))
                                .andExpect(jsonPath("$.properties.topic[0]").value("test_os_topic_1"))
                                .andExpect(jsonPath("$.properties.topic[1]").value("test_os_topic_2"));

                verify(configurationService, times(1)).getConfigurationBySection(sectionName);
        }

        @Test
        void testGetConfigBySection_PathVariable_NotFound() throws Exception {
                // Given
                String sectionName = "NonExistent";
                when(configurationService.getConfigurationBySection(sectionName))
                                .thenReturn(Optional.empty());

                // When & Then
                mockMvc.perform(get("/api/config/section/{sectionName}", sectionName))
                                .andExpect(status().isNotFound());

                verify(configurationService, times(1)).getConfigurationBySection(sectionName);
        }

        @Test
        void testGetConfigBySection_QueryParam_Found() throws Exception {
                // Given
                String sectionName = "Gateway";
                Map<String, Object> properties = new LinkedHashMap<>();
                properties.put("endpoint", "https://xyz.in");
                properties.put("certurl", "https://cloud.internalportal.com");

                ConfigSectionDTO dto = ConfigSectionDTO.builder()
                                .sectionName(sectionName)
                                .properties(properties)
                                .build();

                when(configurationService.getConfigurationBySection(sectionName))
                                .thenReturn(Optional.of(dto));

                // When & Then
                mockMvc.perform(get("/api/config/section")
                                .param("sectionName", sectionName))
                                .andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$.sectionName").value(sectionName))
                                .andExpect(jsonPath("$.properties.endpoint").value("https://xyz.in"))
                                .andExpect(jsonPath("$.properties.certurl").value("https://cloud.internalportal.com"));

                verify(configurationService, times(1)).getConfigurationBySection(sectionName);
        }

        @Test
        void testGetConfigBySection_QueryParam_NotFound() throws Exception {
                // Given
                String sectionName = "Invalid";
                when(configurationService.getConfigurationBySection(sectionName))
                                .thenReturn(Optional.empty());

                // When & Then
                mockMvc.perform(get("/api/config/section")
                                .param("sectionName", sectionName))
                                .andExpect(status().isNotFound());

                verify(configurationService, times(1)).getConfigurationBySection(sectionName);
        }

        @Test
        void testGetAllSections() throws Exception {
                // Given
                Set<String> sections = new HashSet<>(Arrays.asList("Gateway", "CXO", "Order Service"));
                when(configurationService.getAllSectionNames()).thenReturn(sections);

                // When & Then
                mockMvc.perform(get("/api/config/sections"))
                                .andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$", hasSize(3)))
                                .andExpect(jsonPath("$", hasItem("Gateway")))
                                .andExpect(jsonPath("$", hasItem("CXO")))
                                .andExpect(jsonPath("$", hasItem("Order Service")));

                verify(configurationService, times(1)).getAllSectionNames();
        }

        @Test
        void testGetAllSections_Empty() throws Exception {
                // Given
                when(configurationService.getAllSectionNames()).thenReturn(new HashSet<>());

                // When & Then
                mockMvc.perform(get("/api/config/sections"))
                                .andExpect(status().isOk())
                                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                                .andExpect(jsonPath("$", hasSize(0)));

                verify(configurationService, times(1)).getAllSectionNames();
        }

        @Test
        void testLoadConfiguration_Success() throws Exception {
                // Given
                String filePath = "/path/to/config.txt";
                when(configurationService.loadConfigurationFromFile(filePath)).thenReturn(true);

                // When & Then
                mockMvc.perform(post("/api/config/load")
                                .param("filePath", filePath))
                                .andExpect(status().isOk())
                                .andExpect(content().string("Configuration loaded successfully"));

                verify(configurationService, times(1)).loadConfigurationFromFile(filePath);
        }

        @Test
        void testLoadConfiguration_Failure() throws Exception {
                // Given
                String filePath = "/invalid/path.txt";
                when(configurationService.loadConfigurationFromFile(filePath)).thenReturn(false);

                // When & Then
                mockMvc.perform(post("/api/config/load")
                                .param("filePath", filePath))
                                .andExpect(status().isBadRequest())
                                .andExpect(content().string("Failed to load configuration from: " + filePath));

                verify(configurationService, times(1)).loadConfigurationFromFile(filePath);
        }

        @Test
        void testGetConfigBySection_CXO() throws Exception {
                // Given
                String sectionName = "CXO";
                Map<String, Object> properties = new LinkedHashMap<>();
                properties.put("endpoint", "http://internal.cxo.com");
                properties.put("redirect url", "");
                properties.put("broker", "http://cxobroker.in");
                properties.put("topic", Arrays.asList("test_cxo_topic", "test_cxo_topic_1"));

                ConfigSectionDTO dto = ConfigSectionDTO.builder()
                                .sectionName(sectionName)
                                .properties(properties)
                                .build();

                when(configurationService.getConfigurationBySection(sectionName))
                                .thenReturn(Optional.of(dto));

                // When & Then
                mockMvc.perform(get("/api/config/section/{sectionName}", sectionName))
                                .andExpect(status().isOk())
                                .andExpect(jsonPath("$.sectionName").value(sectionName))
                                .andExpect(jsonPath("$.properties.broker").value("http://cxobroker.in"))
                                .andExpect(jsonPath("$.properties.topic", hasSize(2)));

                verify(configurationService, times(1)).getConfigurationBySection(sectionName);
        }
}