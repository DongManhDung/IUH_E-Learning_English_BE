# Community Service - Real-time Messaging System

## 📋 Tổng quan dự án

Community Service là một microservice được phát triển trong hệ thống E-Learning English, chuyên biệt cho việc xử lý tin nhắn và giao tiếp thời gian thực giữa người dùng. Dự án được xây dựng với kiến trúc hiện đại, sử dụng Spring Boot và các công nghệ AWS Cloud.

## 🚀 Các tính năng chính

### 1. Hệ thống tin nhắn thời gian thực
- **Gửi/nhận tin nhắn**: Hỗ trợ gửi tin nhắn văn bản và media giữa người dùng
- **WebSocket**: Giao tiếp thời gian thực với WebSocket handler tùy chỉnh
- **Trạng thái tin nhắn**: Theo dõi trạng thái đã đọc/chưa đọc tin nhắn
- **Lịch sử tin nhắn**: Lấy lịch sử cuộc trò chuyện giữa hai người dùng

### 2. Quản lý tin nhắn nâng cao
- **Thu hồi tin nhắn**: Cho phép người gửi thu hồi tin nhắn đã gửi
- **Xóa cuộc trò chuyện**: Xóa toàn bộ đoạn chat giữa hai người dùng
- **Pin tin nhắn**: Ghim tin nhắn quan trọng

### 3. Hệ thống tương tác (Reactions)
- **6 loại reaction**: LIKE, LOVE, HAHA, WOW, SAD, ANGRY
- **Thêm/xóa reaction**: Người dùng có thể thêm hoặc xóa reaction trên tin nhắn
- **Theo dõi reactions**: Lưu trữ thông tin về người react và loại reaction

### 4. Xử lý Media
- **Upload file**: Hỗ trợ upload các loại file media
- **Thumbnail**: Tạo thumbnail cho hình ảnh/video
- **AWS S3 Integration**: Lưu trữ media trên AWS S3

## 🛠️ Công nghệ và kỹ thuật được sử dụng

### Backend Framework
- **Spring Boot 3.5.5**: Framework chính cho ứng dụng
- **Java 17**: Ngôn ngữ lập trình chính
- **Spring Web**: RESTful API development
- **Spring Boot Starter WebSocket**: Hỗ trợ WebSocket

### Database & Storage
- **Amazon DynamoDB**: NoSQL database chính
- **DynamoDB Enhanced Client**: ORM cho DynamoDB
- **AWS S3**: Lưu trữ file media
- **Spring Data**: Abstraction layer cho database

### Cloud Services (AWS)
- **AWS SDK v2**: Tích hợp với các dịch vụ AWS
- **Amazon Cognito**: Quản lý identity (tích hợp sẵn)
- **Amazon SNS**: Push notification service
- **AWS Region**: ap-southeast-1 (Singapore)

### Configuration & Monitoring
- **Spring Cloud Config**: Centralized configuration management
- **Spring Boot Actuator**: Application monitoring
- **Spring Cache**: Caching mechanism với @EnableCaching

### Development Tools
- **Lombok**: Giảm boilerplate code
- **Jackson**: JSON processing với JSR310 time module
- **Gradle Kotlin DSL**: Build tool hiện đại
- **Java Dotenv**: Environment variables management

### Architecture Patterns
- **Microservices Architecture**: Thiết kế dạng microservice
- **RESTful API**: Chuẩn REST cho API endpoints
- **WebSocket Handler**: Custom handler cho real-time communication
- **Repository Pattern**: Abstraction cho data access
- **Service Layer Pattern**: Business logic separation
- **DTO Pattern**: Data Transfer Objects cho API

### Design Patterns & Best Practices
- **Exception Handling**: Global exception handler
- **Bean Validation**: Input validation
- **Dependency Injection**: Spring IoC container
- **Configuration Classes**: @Configuration classes cho setup
- **Enum Types**: Type-safe constants
- **Builder Pattern**: Lombok @Data annotation

## 📁 Cấu trúc dự án

```
src/main/java/com/fit/communityservice/
├── config/                 # Cấu hình hệ thống
│   ├── AwsConfig.java      # Cấu hình AWS services
│   ├── CacheCleaner.java   # Cache management
│   ├── JacksonConfig.java  # JSON serialization config
│   └── WebSocketConfig.java # WebSocket configuration
├── controller/             # REST API endpoints
│   └── MessageController.java
├── DTO/                    # Data Transfer Objects
│   ├── request/           # Request DTOs
│   └── response/          # Response DTOs
├── entity/                # Domain entities
│   ├── Message.java       # Tin nhắn chính
│   ├── Media.java         # File media
│   └── Reaction.java      # Reactions
├── enums/                 # Enum definitions
│   └── ReactType.java     # Loại reactions
├── exception/             # Exception handling
│   ├── BaseException.java
│   ├── ErrorDetail.java
│   ├── GlobalException.java
│   └── GroupException.java
├── handler/               # WebSocket handlers
│   └── MyWebSocketHandler.java
├── init/                  # Database initialization
│   └── DynamoDBInitializer.java
├── repository/            # Data access layer
│   └── MessageRepository.java
├── service/               # Business logic
│   ├── MessageService.java
│   └── Impl/
│       └── MessageServiceImpl.java
└── utils/                 # Utility classes
    ├── HelperUtils.java
    ├── IdGenerator.java
    └── SystemConstraints.java
```

## 🔧 Cài đặt và chạy dự án

### Yêu cầu hệ thống
- Java 17+
- Gradle 7.0+
- AWS Account (DynamoDB, S3, Cognito)
- Spring Cloud Config Server (port 8888)

### Cài đặt
1. Clone repository
```bash
git clone <repository-url>
cd community-service
```

2. Cấu hình AWS credentials
```bash
aws configure
```

3. Cấu hình application.yml
```yaml
spring:
  application:
    name: community-service
  config:
    import: "configserver:http://localhost:8888"

websocket:
  endpoint: /socket.io
  allowed-origins: "*"
```

4. Build và chạy ứng dụng
```bash
./gradlew build
./gradlew bootRun
```

## 📡 API Endpoints

### Message Management
- `GET /community-service/api/messages/messages` - Lấy lịch sử tin nhắn
- `GET /community-service/api/messages/messages/unread/{receiverID}/{senderID}` - Tin nhắn chưa đọc
- `PUT /community-service/api/messages/messages/read/{receiverID}/{senderID}` - Đánh dấu đã đọc
- `GET /community-service/api/messages/latest-message` - Tin nhắn mới nhất
- `DELETE /community-service/api/messages/delete-chat/{senderID}/{receiverID}` - Xóa cuộc trò chuyện
- `DELETE /community-service/api/messages/recall/{messageId}/{senderID}/{receiverID}` - Thu hồi tin nhắn

### Reactions
- `POST /community-service/api/messages/{messageId}/react` - Thêm reaction
- `DELETE /community-service/api/messages/{messageId}/react/{userId}` - Xóa reaction

### WebSocket
- `ws://localhost:8080/socket.io?userId={userId}` - WebSocket connection

## 🔒 Bảo mật

- **AWS IAM**: Quản lý quyền truy cập AWS services
- **Spring Security**: Authentication và authorization (tích hợp với Cognito)
- **CORS Configuration**: Cấu hình Cross-Origin Resource Sharing
- **Input Validation**: Validation dữ liệu đầu vào

## 🚀 Triển khai

### Environment Variables
- `AWS_REGION`: ap-southeast-1
- `AWS_ACCESS_KEY_ID`: AWS access key
- `AWS_SECRET_ACCESS_KEY`: AWS secret key
- `SPRING_PROFILES_ACTIVE`: production/development

### Docker Support
```dockerfile
FROM openjdk:17-jdk-slim
COPY build/libs/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "/app.jar"]
```

## 📊 Monitoring và Logging

- **Spring Boot Actuator**: Health checks và metrics
- **AWS CloudWatch**: Logging và monitoring
- **Custom Exception Handling**: Centralized error handling
- **Connection Tracking**: WebSocket session monitoring

## 🔄 Tích hợp với hệ thống

- **Spring Cloud Config**: Centralized configuration
- **Service Discovery**: Eureka integration ready
- **Load Balancing**: Spring Cloud LoadBalancer ready
- **Circuit Breaker**: Resilience4j integration ready

## 👥 Đóng góp

1. Fork repository
2. Tạo feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add some AmazingFeature'`)
4. Push to branch (`git push origin feature/AmazingFeature`)
5. Tạo Pull Request


---

*Dự án này là một phần của hệ thống E-Learning English được phát triển bởi sinh viên FIT-IUH*