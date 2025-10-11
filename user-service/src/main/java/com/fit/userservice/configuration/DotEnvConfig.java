package com.fit.userservice.configuration;

import org.springframework.context.annotation.Configuration;
import org.springframework.core.env.ConfigurableEnvironment;
import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.MapPropertySource;
import org.springframework.lang.NonNull;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;

/**
 * Configuration để load environment variables từ .env file
 */
@Configuration
public class DotEnvConfig implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    @Override
    public void initialize(@NonNull ConfigurableApplicationContext applicationContext) {
        System.out.println(" DotEnvConfig initializing...");
        ConfigurableEnvironment environment = applicationContext.getEnvironment();
        
        try {
            // Tìm .env file trong project root
            Path envFile = findEnvFile();
            System.out.println(" Looking for .env file...");
            
            if (envFile != null && Files.exists(envFile)) {
                System.out.println(" Found .env file at: " + envFile.toAbsolutePath());
                Map<String, Object> envProperties = loadEnvFile(envFile);
                
                if (!envProperties.isEmpty()) {
                    MapPropertySource envPropertySource = new MapPropertySource("envFile", envProperties);
                    environment.getPropertySources().addFirst(envPropertySource);
                    System.out.println(" Loaded .env file successfully with " + envProperties.size() + " properties");
                    
                    // Debug: Print loaded properties (mask sensitive values)
                    envProperties.forEach((key, value) -> {
                        String maskedValue = key.toLowerCase().contains("password") || key.toLowerCase().contains("secret") 
                            ? "***" + value.toString().substring(Math.max(0, value.toString().length() - 4))
                            : value.toString();
                        System.out.println("   " + key + "=" + maskedValue);
                    });
                    
                    // Set system properties as well for compatibility
                    envProperties.forEach((key, value) -> {
                        System.setProperty(key, value.toString());
                    });
                }
            } else {
                System.out.println(" .env file not found. Using system environment variables.");
                System.out.println("   Current directory: " + Paths.get("").toAbsolutePath());
            }
        } catch (Exception e) {
            System.out.println(" Error loading .env file: " + e.getMessage());
            e.printStackTrace();
            System.out.println("Using system environment variables as fallback.");
        }
    }
    
    private Path findEnvFile() {
        System.out.println(" Starting search for .env file...");
        System.out.println("   Working directory: " + System.getProperty("user.dir"));
        System.out.println("   Current path: " + Paths.get("").toAbsolutePath());
        
        // Thử các path có thể có cho .env file
        String[] possiblePaths = {
            ".env",                                                     // Current directory
            "user-service/.env",                                       // In user-service folder
            "../.env",                                                 // Parent directory
            "../../.env",                                              // Project root
            "../user-service/.env",                                    // From other module
            "c:/HOCTAP/KLTN/BE-KLTN/iuh_e-learning_english_be/user-service/.env",  // Absolute path
            System.getProperty("user.dir") + "/.env",                  // Working directory
            System.getProperty("user.dir") + "/user-service/.env",     // Working directory + user-service
            System.getProperty("user.dir") + "/../.env"                // Parent of working directory
        };
        
        for (String pathStr : possiblePaths) {
            Path envFile = Paths.get(pathStr).toAbsolutePath().normalize();
            System.out.println("  Checking: " + envFile);
            if (Files.exists(envFile)) {
                System.out.println("  Found at: " + envFile);
                return envFile;
            }
        }
        
        // Fallback: search from current directory up to root
        Path currentPath = Paths.get("").toAbsolutePath();
        while (currentPath != null) {
            Path envFile = currentPath.resolve(".env");
            System.out.println("  Searching: " + envFile);
            if (Files.exists(envFile)) {
                System.out.println("" + envFile);
                return envFile;
            }
            currentPath = currentPath.getParent();
        }
        
        return null;
    }
    
    private Map<String, Object> loadEnvFile(Path envFile) throws IOException {
        Map<String, Object> properties = new HashMap<>();
        
        try (BufferedReader reader = new BufferedReader(new FileReader(envFile.toFile()))) {
            String line;
            while ((line = reader.readLine()) != null) {
                line = line.trim();
                
                // Skip empty lines and comments
                if (line.isEmpty() || line.startsWith("#")) {
                    continue;
                }
                
                // Parse key=value pairs
                int separatorIndex = line.indexOf('=');
                if (separatorIndex > 0) {
                    String key = line.substring(0, separatorIndex).trim();
                    String value = line.substring(separatorIndex + 1).trim();
                    
                    // Remove quotes if present
                    if ((value.startsWith("\"") && value.endsWith("\"")) ||
                        (value.startsWith("'") && value.endsWith("'"))) {
                        value = value.substring(1, value.length() - 1);
                    }
                    
                    properties.put(key, value);
                }
            }
        }
        
        return properties;
    }
}
