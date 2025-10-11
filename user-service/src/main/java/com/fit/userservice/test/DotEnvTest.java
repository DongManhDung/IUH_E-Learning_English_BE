package com.fit.userservice.test;

import java.io.FileInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

public class DotEnvTest {
    public static void main(String[] args) {
        System.out.println("🧪 Testing .env file loading...");
        System.out.println("Working directory: " + System.getProperty("user.dir"));
        
        String[] possiblePaths = {
            ".env",
            "user-service/.env",
            "../user-service/.env",
            "c:/HOCTAP/KLTN/BE-KLTN/iuh_e-learning_english_be/user-service/.env",
            "./user-service/.env"
        };
        
        for (String pathStr : possiblePaths) {
            Path envPath = Paths.get(pathStr);
            System.out.println("\n🔍 Checking: " + envPath.toAbsolutePath());
            System.out.println("   Exists: " + Files.exists(envPath));
            System.out.println("   Readable: " + Files.isReadable(envPath));
            
            if (Files.exists(envPath)) {
                System.out.println("✅ FOUND .env file!");
                try {
                    Properties props = new Properties();
                    props.load(new FileInputStream(envPath.toFile()));
                    
                    System.out.println("📋 Content:");
                    props.forEach((key, value) -> {
                        String maskedValue = key.toString().toLowerCase().contains("password") || 
                                           key.toString().toLowerCase().contains("secret") 
                                           ? "***" + value.toString().substring(Math.max(0, value.toString().length() - 4))
                                           : value.toString();
                        System.out.println("   " + key + "=" + maskedValue);
                    });
                    
                    // Test specific variables
                    System.out.println("\n🧪 Testing specific variables:");
                    System.out.println("   GOOGLE_CLIENT_ID: " + (props.getProperty("GOOGLE_CLIENT_ID") != null ? "✅ Found" : "❌ Not found"));
                    System.out.println("   MAIL_USERNAME: " + (props.getProperty("MAIL_USERNAME") != null ? "✅ Found" : "❌ Not found"));
                    
                    return;
                } catch (Exception e) {
                    System.err.println("❌ Error reading file: " + e.getMessage());
                }
            }
        }
        
        System.out.println("\n❌ No .env file found in any location!");
        
        // List current directory contents
        System.out.println("\n📁 Current directory contents:");
        try {
            Files.list(Paths.get(".")).forEach(path -> 
                System.out.println("   " + path.getFileName())
            );
        } catch (Exception e) {
            System.err.println("Cannot list directory: " + e.getMessage());
        }
    }
}