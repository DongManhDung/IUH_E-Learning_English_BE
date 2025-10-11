package com.fit.userservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Properties;

@SpringBootApplication
public class UserServiceApplication {

	public static void main(String[] args) {
		// Load .env file trước khi start Spring
		loadDotEnv();
		SpringApplication.run(UserServiceApplication.class, args);
	}
	
	private static void loadDotEnv() {
		System.out.println(" Loading .env file...");
		
		// Tìm file .env
		String[] possiblePaths = {
			".env",
			"user-service/.env",
			"../user-service/.env",
			"c:/HOCTAP/KLTN/BE-KLTN/iuh_e-learning_english_be/user-service/.env",
			System.getProperty("user.dir") + "/.env",                  // Working directory
            System.getProperty("user.dir") + "/user-service/.env",     // Working directory + user-service
            System.getProperty("user.dir") + "/../.env"
		};
		
		for (String pathStr : possiblePaths) {
			Path envPath = Paths.get(pathStr);
			System.out.println(" Checking: " + envPath.toAbsolutePath());
			
			if (Files.exists(envPath)) {
				System.out.println(" Found .env file at: " + envPath.toAbsolutePath());
				try {
					Properties props = new Properties();
					props.load(new FileInputStream(envPath.toFile()));
					
					// Set system properties
					props.forEach((key, value) -> {
						System.setProperty(key.toString(), value.toString());
						String maskedValue = key.toString().toLowerCase().contains("password") || 
											key.toString().toLowerCase().contains("secret") 
											? "***" + value.toString().substring(Math.max(0, value.toString().length() - 4))
											: value.toString();
						System.out.println(" Loaded: " + key + "=" + maskedValue);
					});
					
					System.out.println(" Successfully loaded " + props.size() + " environment variables");
					return;
				} catch (IOException e) {
					System.err.println(" Error reading .env file: " + e.getMessage());
				}
			}
		}
		
		System.out.println(" No .env file found. Using system environment variables.");
		System.out.println("   Working directory: " + System.getProperty("user.dir"));
	}

}
