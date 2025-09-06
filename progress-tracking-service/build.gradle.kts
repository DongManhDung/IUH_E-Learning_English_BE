plugins {
	java
	id("org.springframework.boot") version "3.5.5"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.fit.progresstrackingservice"
version = "0.0.1-SNAPSHOT"
description = "Demo project for Spring Boot"

java {
	toolchain {
		languageVersion = JavaLanguageVersion.of(17)
	}
}

configurations {
	compileOnly {
		extendsFrom(configurations.annotationProcessor.get())
	}
}

repositories {
	mavenCentral()
}

dependencies {
	// Spring Boot
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("org.springframework.boot:spring-boot-starter-websocket")
	implementation("org.springframework.boot:spring-boot-starter-data-redis")
	compileOnly("org.projectlombok:lombok")
	developmentOnly("org.springframework.boot:spring-boot-devtools")
	annotationProcessor("org.projectlombok:lombok")

	// Spring Cloud Config
	implementation("org.springframework.cloud:spring-cloud-starter-config:4.3.0")

	// AWS SDK dependencies (đồng bộ version 2.29.43)
	implementation("software.amazon.awssdk:s3:2.29.43")
	implementation("software.amazon.awssdk:dynamodb:2.29.43")
	implementation("software.amazon.awssdk:dynamodb-enhanced:2.29.43")
	implementation("software.amazon.awssdk:cognitoidentityprovider:2.29.43")
	implementation("software.amazon.awssdk:core:2.29.43")
	implementation("software.amazon.awssdk:sns:2.29.43")
	implementation("software.amazon.awssdk:url-connection-client:2.29.43")
	implementation("software.amazon.awssdk:http-client-spi:2.29.43")

	// Spring Data DynamoDB
	implementation("com.github.derjust:spring-data-dynamodb:5.1.0")

	// dotenv
	implementation("me.paulschwarz:spring-dotenv:4.0.0") // Spring integration
	implementation("io.github.cdimascio:java-dotenv:5.2.2") // Java standalone dotenv

	// Jackson
	implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.18.2")

	// Test
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")

}

tasks.withType<Test> {
	useJUnitPlatform()
}
