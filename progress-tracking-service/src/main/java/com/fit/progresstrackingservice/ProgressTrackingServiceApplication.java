package com.fit.progresstrackingservice;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.boot.autoconfigure.amqp.RabbitAutoConfiguration;
import org.springframework.cache.annotation.EnableCaching;

@EnableCaching
@SpringBootApplication
public class ProgressTrackingServiceApplication {

	public static void main(String[] args) {
		SpringApplication.run(ProgressTrackingServiceApplication.class, args);
	}

}
