plugins {
	java
	id("org.springframework.boot") version "3.5.5"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.fit.communityservice"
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
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-web")
	compileOnly("org.projectlombok:lombok")
//	developmentOnly("org.springframework.boot:spring-boot-devtools")
	annotationProcessor("org.projectlombok:lombok")
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    // https://mvnrepository.com/artifact/org.springframework.cloud/spring-cloud-starter-config
    implementation("org.springframework.cloud:spring-cloud-starter-config:4.3.0")

	// AWS SDK (v2)
	implementation("software.amazon.awssdk:s3:2.29.43")
	implementation("software.amazon.awssdk:dynamodb:2.29.43")
	implementation("software.amazon.awssdk:dynamodb-enhanced:2.29.43")
	implementation("software.amazon.awssdk:cognitoidentityprovider:2.29.43")
	implementation("software.amazon.awssdk:sns:2.29.43")

	// Spring Data DynamoDB (fork mới nhất, thay cho derjust)
	implementation("io.github.cdimascio:java-dotenv:5.2.2")
//    implementation("me.paulschwarz:spring-dotenv:3.0.0")
	// Jackson
	implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.18.2")
    implementation("org.jetbrains:annotations:24.1.0")
	// Test
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")

    //WebSocket
    implementation("org.springframework.boot:spring-boot-starter-websocket")
}

tasks.withType<Test> {
	useJUnitPlatform()
}
