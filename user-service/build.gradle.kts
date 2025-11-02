plugins {
	java
	id("org.springframework.boot") version "3.5.5"
	id("io.spring.dependency-management") version "1.1.7"
}

group = "com.fit"
version = "0.0.1-SNAPSHOT"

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
	// ===== Spring Boot Starters =====
	implementation("org.springframework.boot:spring-boot-starter-data-jpa")
	implementation("org.springframework.boot:spring-boot-starter-web")
	implementation("org.springframework.boot:spring-boot-starter-oauth2-resource-server")
	implementation("org.springframework.boot:spring-boot-starter-security")
	implementation("org.springframework.boot:spring-boot-starter-validation")
	implementation("org.springframework.boot:spring-boot-starter-actuator")
	implementation("org.springframework.boot:spring-boot-starter-amqp")

	// ===== Spring Cloud =====
	implementation("org.springframework.cloud:spring-cloud-starter-openfeign:4.2.0")
//	implementation("org.springframework.cloud:spring-cloud-starter-netflix-eureka-client")
	implementation("org.springframework.cloud:spring-cloud-starter-config:4.3.0")

	// ===== Security & Serialization =====
	implementation("org.springframework.security:spring-security-crypto:6.4.2")
	implementation("com.fasterxml.jackson.datatype:jackson-datatype-jsr310:2.18.2")

	// ===== Mapping & Boilerplate Reduction =====
	implementation("org.mapstruct:mapstruct:1.6.3")
	compileOnly("org.projectlombok:lombok")
	annotationProcessor("org.projectlombok:lombok")
	annotationProcessor("org.mapstruct:mapstruct-processor:1.6.3")
	annotationProcessor("org.projectlombok:lombok-mapstruct-binding:0.2.0")

	// ===== Dev tools =====
	developmentOnly("org.springframework.boot:spring-boot-devtools")

	// ===== Database =====
	runtimeOnly("org.postgresql:postgresql")

	// ===== Testing =====
	testImplementation("org.springframework.boot:spring-boot-starter-test")
	testImplementation("org.springframework.security:spring-security-test")
	testRuntimeOnly("org.junit.platform:junit-platform-launcher")
// gửi mail
	implementation("org.springframework.boot:spring-boot-starter-mail")
	implementation("org.springframework.boot:spring-boot-starter-thymeleaf")
    implementation("com.sun.mail:jakarta.mail:2.0.1")

	implementation("org.springframework.boot:spring-boot-starter-oauth2-client")

	// ===== Environment Variables =====
	implementation("me.paulschwarz:spring-dotenv:4.0.0")


}

tasks.withType<Test> {
	useJUnitPlatform()
}
