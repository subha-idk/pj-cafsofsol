package com.subha.customconfig;

import com.subha.customconfig.dto.ConfigSectionDTO;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ConfigurationIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    @TempDir
    Path tempDir;

    private String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/api/config";
    }

    @Test
    void testFullWorkflow() throws IOException {
        // Step 1: Create config file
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

        Path configFile = tempDir.resolve("config.txt");
        Files.writeString(configFile, configContent);

        // Step 2: Load configuration
        String loadUrl = baseUrl + "/load?filePath=" + configFile.toString();
        ResponseEntity<String> loadResponse = restTemplate.postForEntity(loadUrl, null, String.class);
        assertEquals(HttpStatus.OK, loadResponse.getStatusCode());
        assertEquals("Configuration loaded successfully", loadResponse.getBody());

        // Step 3: Get all sections
        String sectionsUrl = baseUrl + "/sections";
        ResponseEntity<Set<String>> sectionsResponse = restTemplate.exchange(
                sectionsUrl,
                HttpMethod.GET,
                null,
                new ParameterizedTypeReference<Set<String>>() {}
        );
        assertEquals(HttpStatus.OK, sectionsResponse.getStatusCode());
        assertNotNull(sectionsResponse.getBody());
        assertEquals(3, sectionsResponse.getBody().size());

        // Step 4: Get Gateway section
        String gatewayUrl = baseUrl + "/section/Gateway";
        ResponseEntity<ConfigSectionDTO> gatewayResponse =
                restTemplate.getForEntity(gatewayUrl, ConfigSectionDTO.class);
        assertEquals(HttpStatus.OK, gatewayResponse.getStatusCode());
        assertNotNull(gatewayResponse.getBody());
        assertEquals("Gateway", gatewayResponse.getBody().getSectionName());
        assertEquals("https://xyz.in", gatewayResponse.getBody().getProperties().get("endpoint"));

        // Step 5: Get Order Service section with query param
        String orderServiceUrl = baseUrl + "/section?sectionName=Order Service";
        ResponseEntity<ConfigSectionDTO> orderServiceResponse =
                restTemplate.getForEntity(orderServiceUrl, ConfigSectionDTO.class);
        assertEquals(HttpStatus.OK, orderServiceResponse.getStatusCode());
        assertNotNull(orderServiceResponse.getBody());
        assertEquals("Order Service", orderServiceResponse.getBody().getSectionName());
        assertEquals("https://orbroker.in", orderServiceResponse.getBody().getProperties().get("broker"));

        @SuppressWarnings("unchecked")
        List<String> topics = (List<String>) orderServiceResponse.getBody().getProperties().get("topic");
        assertEquals(2, topics.size());
        assertTrue(topics.contains("test_os_topic_1"));
        assertTrue(topics.contains("test_os_topic_2"));

        // Step 6: Try to get non-existent section
        String nonExistentUrl = baseUrl + "/section/NonExistent";
        ResponseEntity<ConfigSectionDTO> notFoundResponse =
                restTemplate.getForEntity(nonExistentUrl, ConfigSectionDTO.class);
        assertEquals(HttpStatus.NOT_FOUND, notFoundResponse.getStatusCode());
    }

    @Test
    void testLoadInvalidFile() {
        // When
        String loadUrl = baseUrl + "/load?filePath=/invalid/path/config.txt";
        ResponseEntity<String> response = restTemplate.postForEntity(loadUrl, null, String.class);

        // Then
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertTrue(response.getBody().contains("Failed to load configuration"));
    }
}
