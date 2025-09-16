package com.example;

import org.junit.Test;
import org.junit.runner.RunWith;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.web.server.LocalServerPort;
import org.springframework.test.context.junit4.SpringRunner;

import java.util.Map;

import static org.junit.Assert.*;

/**
 * Integration tests for HelloWorldApplication
 * Tests that all dependencies are working correctly after version updates
 */
@RunWith(SpringRunner.class)
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
public class HelloWorldApplicationTest {

    @LocalServerPort
    private int port;

    private TestRestTemplate restTemplate = new TestRestTemplate();

    @Test
    public void testHelloEndpoint() {
        String response = restTemplate.getForObject(
            "http://localhost:" + port + "/", String.class);
        
        assertNotNull("Response should not be null", response);
        assertTrue("Response should contain 'Hello World'", 
                  response.contains("Hello World"));
    }

    @Test
    public void testVersionsEndpoint() {
        @SuppressWarnings("unchecked")
        Map<String, String> response = restTemplate.getForObject(
            "http://localhost:" + port + "/versions", Map.class);
        
        assertNotNull("Response should not be null", response);
        
        // Test Jackson functionality
        assertTrue("Should have Jackson JSON response", 
                  response.containsKey("jackson-json"));
        assertTrue("Should have Jackson YAML response", 
                  response.containsKey("jackson-yaml"));
        
        // Test Commons Lang3 functionality
        assertTrue("Should have Commons Lang3 response", 
                  response.containsKey("commons-lang3"));
        assertEquals("Should capitalize and trim string", 
                    "Hello world", response.get("commons-lang3"));
        
        // Test Guava functionality
        assertTrue("Should have Guava response", 
                  response.containsKey("guava-list"));
        assertEquals("Should join list elements", 
                    "dependency, version, test", response.get("guava-list"));
        
        // Test Commons IO functionality
        assertTrue("Should have Commons IO response", 
                  response.containsKey("commons-io"));
    }

    @Test
    public void testDependencyInfoEndpoint() {
        @SuppressWarnings("unchecked")
        Map<String, Object> response = restTemplate.getForObject(
            "http://localhost:" + port + "/dependency-info", Map.class);
        
        assertNotNull("Response should not be null", response);
        
        // Should have Java version info
        assertTrue("Should have Java version", 
                  response.containsKey("java.version"));
        assertTrue("Should have Java vendor", 
                  response.containsKey("java.vendor"));
    }

    @Test
    public void testHealthEndpoint() {
        @SuppressWarnings("unchecked")
        Map<String, String> response = restTemplate.getForObject(
            "http://localhost:" + port + "/health", Map.class);
        
        assertNotNull("Response should not be null", response);
        assertEquals("Health status should be UP", 
                    "UP", response.get("status"));
        assertTrue("Should have status message", 
                  response.containsKey("message"));
    }
}