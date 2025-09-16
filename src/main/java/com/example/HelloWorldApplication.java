package com.example;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.dataformat.yaml.YAMLFactory;
import com.google.common.collect.Lists;
import org.apache.commons.lang3.StringUtils;
import org.apache.commons.io.FileUtils;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Simple Hello World application that demonstrates usage of multiple OSS libraries
 * with potentially conflicting dependencies.
 * 
 * This application is designed to test Dependabot's ability to handle version upgrades
 * across libraries with shared transitive dependencies.
 */
@SpringBootApplication
@RestController
public class HelloWorldApplication {
    
    private static final Logger logger = LoggerFactory.getLogger(HelloWorldApplication.class);
    private final ObjectMapper jsonMapper = new ObjectMapper();
    private final ObjectMapper yamlMapper = new ObjectMapper(new YAMLFactory());

    public static void main(String[] args) {
        logger.info("Starting Hello World application with dependency version testing...");
        SpringApplication.run(HelloWorldApplication.class, args);
    }

    @GetMapping("/")
    public String hello() {
        return "Hello World! Dependency versions loaded successfully.";
    }

    @GetMapping("/versions")
    public Map<String, String> getVersionInfo() {
        Map<String, String> versions = new HashMap<>();
        
        // Demonstrate Jackson usage
        try {
            String jsonData = jsonMapper.writeValueAsString(Map.of("message", "Hello from Jackson JSON"));
            versions.put("jackson-json", jsonData);
            
            String yamlData = yamlMapper.writeValueAsString(Map.of("message", "Hello from Jackson YAML"));
            versions.put("jackson-yaml", yamlData);
        } catch (Exception e) {
            logger.error("Error with Jackson serialization", e);
            versions.put("jackson-error", e.getMessage());
        }
        
        // Demonstrate Apache Commons usage
        String testString = "  hello world  ";
        versions.put("commons-lang3", StringUtils.capitalize(StringUtils.trim(testString)));
        
        // Demonstrate Guava usage
        List<String> list = Lists.newArrayList("dependency", "version", "test");
        versions.put("guava-list", String.join(", ", list));
        
        // Demonstrate Commons IO usage
        try {
            File tempFile = File.createTempFile("test", ".txt");
            FileUtils.writeStringToFile(tempFile, "Commons IO test", StandardCharsets.UTF_8);
            String content = FileUtils.readFileToString(tempFile, StandardCharsets.UTF_8);
            versions.put("commons-io", content);
            tempFile.delete();
        } catch (IOException e) {
            logger.error("Error with Commons IO", e);
            versions.put("commons-io-error", e.getMessage());
        }
        
        return versions;
    }

    @GetMapping("/dependency-info")
    public Map<String, Object> getDependencyInfo() {
        Map<String, Object> info = new HashMap<>();
        
        // Get library versions from packages
        Package[] packages = Package.getPackages();
        for (Package pkg : packages) {
            if (pkg.getName().startsWith("com.fasterxml.jackson") ||
                pkg.getName().startsWith("org.apache.commons") ||
                pkg.getName().startsWith("com.google.common") ||
                pkg.getName().startsWith("org.springframework")) {
                
                String version = pkg.getImplementationVersion();
                if (version != null) {
                    info.put(pkg.getName(), version);
                }
            }
        }
        
        // Add runtime information
        info.put("java.version", System.getProperty("java.version"));
        info.put("java.vendor", System.getProperty("java.vendor"));
        
        return info;
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        Map<String, String> status = new HashMap<>();
        status.put("status", "UP");
        status.put("message", "Application is running with all dependencies loaded");
        return status;
    }
}