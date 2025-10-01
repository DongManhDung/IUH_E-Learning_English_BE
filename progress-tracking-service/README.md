# Progress Tracking Service

## 📖 Tổng quan

**Progress Tracking Service** là một microservice trong hệ thống E-Learning English, chuyên trách theo dõi và phân tích tiến độ học tập của người dùng qua các kỹ năng tiếng Anh: **Listening**, **Speaking**, **Reading**, **Writing**, và **Practicing**. Service này cung cấp các tính năng analytics, reporting và insights để giúp người dùng và hệ thống theo dõi hiệu quả học tập.

## 🚀 Tính năng chính

### 1. Theo dõi tiến độ học tập (Progress Tracking)
- **Listening Sessions**: Theo dõi điểm số, thời gian, độ chính xác trong các bài nghe
- **Speaking Sessions**: Ghi lại kết quả phát âm, dialogue speaking
- **Reading Sessions**: Theo dõi câu trả lời và điểm số đọc hiểu
- **Writing Sessions**: Lưu trữ bài viết và đánh giá
- **Practicing Sessions**: Theo dõi các bài tập thực hành tổng hợp

### 2. Quản lý mục tiêu hàng ngày (Daily Goals)
- Đặt mục tiêu thời gian học tập hàng ngày
- Theo dõi tiến độ hoàn thành mục tiêu
- Báo cáo trạng thái đạt/chưa đạt mục tiêu

### 3. Analytics & Reporting
- **Overall Stats**: Thống kê tổng quan về tất cả kỹ năng
- **Progress Reports**: Báo cáo chi tiết theo khoảng thời gian
- **Weekly Reports**: Báo cáo tuần
- **User Insights**: Phân tích xu hướng học tập và đưa ra khuyến nghị

### 4. Real-time Progress Updates
- Nhận message real-time từ các learning services thông qua RabbitMQ
- Cập nhật tiến độ ngay lập tức khi người dùng hoàn thành bài học
- WebSocket support cho real-time notifications

### 5. File Management (S3 Integration)
- Upload và quản lý file audio, hình ảnh liên quan đến bài học
- Tích hợp AWS S3 cho lưu trữ đám mây
- Hỗ trợ file size lên đến 20MB

## 🏗️ Kiến trúc hệ thống

### Microservices Architecture
```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│ Listening       │    │ Speaking        │    │ Reading         │
│ Service         │    │ Service         │    │ Service         │
└─────────┬───────┘    └─────────┬───────┘    └─────────┬───────┘
          │                      │                      │
          └──────────────────────┼──────────────────────┘
                                 │
          ┌─────────────────┐    │    ┌─────────────────┐
          │ Writing         │    │    │ Practicing      │
          │ Service         │    │    │ Service         │
          └─────────┬───────┘    │    └─────────┬───────┘
                    │            │              │
                    └────────────┼──────────────┘
                                 │
                    ┌────────────▼──────────────┐
                    │ Progress Tracking Service │
                    │ (Message Consumer)        │
                    └─────────────┬─────────────┘
                                  │
                    ┌─────────────▼─────────────┐
                    │ Analytics & Reporting     │
                    │ Dashboard                 │
                    └───────────────────────────┘
```

### Database Architecture
- **Primary Database**: AWS DynamoDB
- **Caching Layer**: Redis
- **File Storage**: AWS S3

## 🛠️ Công nghệ sử dụng

### Backend Framework
- **Spring Boot 3.5.5** - Core framework
- **Java 17** - Programming language
- **Spring WebSocket** - Real-time communication
- **Spring Cloud Config** - Configuration management
- **Spring Data Redis** - Caching
- **Spring AMQP** - Message queue integration

### Database & Storage
- **AWS DynamoDB Enhanced** - NoSQL database với enhanced client
- **Redis** - In-memory caching và session storage
- **AWS S3** - File storage service

### Message Queue
- **RabbitMQ** - Message broker cho inter-service communication
- **Spring AMQP** - RabbitMQ integration

### AWS Services
- **AWS SDK v2** - Tích hợp đầy đủ với AWS services
- **DynamoDB** - Primary database
- **S3** - File storage
- **Cognito Identity Provider** - User authentication
- **SNS** - Push notifications

### DevOps & Tools
- **Docker** - Containerization với multi-stage build
- **Gradle** - Build tool với Kotlin DSL
- **Lombok** - Code generation
- **Jackson** - JSON processing với JSR310 support

### Monitoring & Logging
- **SLF4J + Logback** - Logging framework
- **Spring Boot Actuator** - Health checks và metrics

## 📁 Cấu trúc project

```
src/main/java/com/fit/progresstrackingservice/
├── config/                 # Cấu hình
│   ├── AwsConfig.java      # AWS services configuration
│   ├── RabbitConfig.java   # RabbitMQ configuration
│   └── CacheCleaner.java   # Cache management
├── controller/             # REST Controllers
│   ├── AnalyticsController.java
│   ├── DailyGoalController.java
│   ├── ListeningController.java
│   ├── SpeakingController.java
│   ├── ReadingController.java
│   ├── WritingController.java
│   ├── PracticingController.java
│   └── S3Controller.java
├── dto/                   # Data Transfer Objects
│   ├── request/          # Request DTOs
│   └── response/         # Response DTOs
├── entity/               # DynamoDB Entities
│   ├── ListeningSession.java
│   ├── SpeakingSession.java
│   ├── ReadingSession.java
│   ├── WritingSession.java
│   ├── PracticingSession.java
│   ├── DailyGoal.java
│   ├── AIConversation.java
│   └── Feedback.java
├── listener/             # RabbitMQ Message Listeners
│   ├── ListeningProgressListener.java
│   ├── SpeakingProgressListener.java
│   ├── ReadingProgressListener.java
│   ├── WritingProgressListener.java
│   └── PracticingProgressListener.java
├── repository/           # DynamoDB Repositories
├── service/             # Business Logic Services
│   ├── AnalyticsService.java
│   ├── ListeningSessionService.java
│   ├── SpeakingSessionService.java
│   ├── ReadingSessionService.java
│   ├── WritingSessionService.java
│   ├── PracticingSessionService.java
│   └── S3Service.java
├── exception/           # Exception Handling
├── init/               # Database Initialization
└── utils/              # Utility Classes
```

## 🔧 Cài đặt và chạy

### Yêu cầu hệ thống
- **Java 17** hoặc cao hơn
- **Gradle 8.5** hoặc cao hơn
- **Redis Server**
- **RabbitMQ Server**
- **AWS Account** với quyền truy cập DynamoDB, S3, Cognito, SNS

### Cài đặt

1. **Clone repository**
```bash
git clone <repository-url>
cd progress-tracking-service
```

2. **Cấu hình môi trường**
```bash
# Tạo file .env hoặc cấu hình environment variables
export AWS_ACCESS_KEY_ID=your_access_key
export AWS_SECRET_ACCESS_KEY=your_secret_key
export AWS_REGION=your_region
```

3. **Cấu hình application.yml**
```yaml
spring:
  data:
    redis:
      host: localhost
      port: 6379
  rabbitmq:
    host: localhost
    port: 5672
    username: admin
    password: admin
```

4. **Build project**
```bash
./gradlew build
```

5. **Chạy application**
```bash
./gradlew bootRun
```

### Chạy với Docker

1. **Build Docker image**
```bash
docker build -t progress-tracking-service .
```

2. **Chạy container**
```bash
docker run -p 8080:8080 \
  -e AWS_ACCESS_KEY_ID=your_key \
  -e AWS_SECRET_ACCESS_KEY=your_secret \
  progress-tracking-service
```

## 📊 API Documentation

### Analytics APIs

#### 1. Lấy thống kê tổng quan
```http
GET /progress-tracking/api/analytics/user/{userId}/overall-stats
```

#### 2. Tạo báo cáo tiến độ
```http
GET /progress-tracking/api/analytics/user/{userId}/progress-report?startDate=2024-01-01&endDate=2024-01-31&period=daily
```

#### 3. Báo cáo tuần
```http
GET /progress-tracking/api/analytics/user/{userId}/weekly-report
```

### Session Management APIs

#### Listening Sessions
```http
GET /progress-tracking/api/listening/user/{userId}/sessions
POST /progress-tracking/api/listening/sessions
PUT /progress-tracking/api/listening/sessions/{sessionId}
```

#### Speaking Sessions
```http
GET /progress-tracking/api/speaking/user/{userId}/sessions
POST /progress-tracking/api/speaking/sessions
```

#### Reading Sessions
```http
GET /progress-tracking/api/reading/user/{userId}/sessions
POST /progress-tracking/api/reading/sessions
```

#### Writing Sessions
```http
GET /progress-tracking/api/writing/user/{userId}/sessions
POST /progress-tracking/api/writing/sessions
```

### Daily Goals APIs
```http
GET /progress-tracking/api/daily-goals/user/{userId}
POST /progress-tracking/api/daily-goals
PUT /progress-tracking/api/daily-goals/{goalId}
```

### File Upload APIs
```http
POST /progress-tracking/api/s3/upload
GET /progress-tracking/api/s3/download/{fileName}
```

## 🔄 Message Queue Integration

Service sử dụng RabbitMQ để nhận message từ các learning services:

### Queue Configuration
```
Exchange: learning.exchange (Topic Exchange)

Queues & Routing Keys:
- listening.queue  → learning.listening
- speaking.queue   → learning.speaking  
- reading.queue    → learning.reading
- writing.queue    → learning.writing
- practicing.queue → learning.practicing
```

### Message Flow
1. **Learning Service** hoàn thành session → gửi message
2. **Progress Tracking Service** nhận message qua listener
3. **Xử lý và lưu** vào DynamoDB
4. **Cập nhật cache** trong Redis
5. **Thông báo real-time** qua WebSocket (nếu cần)

## 💾 Database Schema (DynamoDB)

### ListeningSession Table
```
Partition Key: id (Long)
Attributes: userId, conversationId, testId, score, timeSpent, startTime, completedAt, status...
```

### SpeakingSession Table
```
Partition Key: id (Long)
Attributes: userId, conversationId, score, accuracyPercent, timeSpent, startTime, completedAt...
```

### DailyGoal Table
```
Partition Key: id (Long)
Attributes: userId, targetMinutes, completedMinutes, achieved...
```

## 🧪 Testing

### Chạy tests
```bash
# Unit tests
./gradlew test

# Integration tests
./gradlew integrationTest

# Test coverage report
./gradlew jacocoTestReport
```

### Test Configuration
- **JUnit 5** - Testing framework
- **Spring Boot Test** - Integration testing
- **TestContainers** - Database testing (nếu có)

## 📈 Monitoring & Performance

### Metrics
- Session creation rate
- Message processing time
- Database query performance
- Cache hit ratio
- File upload success rate

### Health Checks
```http
GET /actuator/health
GET /actuator/metrics
GET /actuator/info
```

### Logging
- **Structured logging** với JSON format
- **Log levels**: ERROR, WARN, INFO, DEBUG
- **Log aggregation** tương thích với ELK Stack

## 🔒 Bảo mật

### Authentication & Authorization
- Tích hợp **AWS Cognito** cho user authentication
- **JWT token** validation
- **Role-based access control**

### Data Security
- **Encryption at rest** với DynamoDB
- **Encryption in transit** với HTTPS/TLS
- **Sensitive data masking** trong logs

## 🚀 Deployment

### Environment Profiles
- **local**: Development environment
- **dev**: Development server
- **staging**: Pre-production testing
- **prod**: Production environment

### CI/CD Pipeline
```yaml
# Ví dụ GitHub Actions workflow
stages:
  - build
  - test
  - security-scan
  - docker-build
  - deploy
```

### Scaling Considerations
- **Horizontal scaling** với multiple instances
- **Database sharding** theo userId
- **Cache partitioning** cho Redis
- **Message queue clustering** cho RabbitMQ

## ✅ Tổng kết hệ thống

### 1. Service Layer (Lớp dịch vụ)
✅ **ListeningSessionService**: Xử lý tiến độ nghe  
✅ **SpeakingSessionService**: Xử lý tiến độ nói  
✅ **WritingSessionService**: Xử lý tiến độ viết  
✅ **ReadingSessionService**: Xử lý tiến độ đọc  
✅ **PracticingSessionService**: Xử lý tiến độ luyện tập  
✅ **AnalyticsService**: Phân tích và báo cáo tiến độ  

### 2. Message Listener (Lắng nghe tin nhắn từ RabbitMQ)
✅ Nhận message từ các service khác qua topic exchange  
✅ Xử lý message với routing key tương ứng từng skill  
✅ Tự động cập nhật tiến độ học vào DynamoDB  

### 3. Controller Layer (Lớp điều khiển API)
✅ **ListeningController**: API cho tiến độ nghe  
✅ **SpeakingController**: API cho tiến độ nói  
✅ **WritingController**: API cho tiến độ viết  
✅ **ReadingController**: API cho tiến độ đọc  
✅ **PracticingController**: API cho tiến độ luyện tập  
✅ **DailyGoalController**: API quản lý mục tiêu hàng ngày  
✅ **AnalyticsController**: API phân tích và báo cáo  

### 4. RabbitMQ Configuration (Cấu hình tin nhắn)
✅ Topic exchange với routing keys  
✅ Dead Letter Queue xử lý lỗi  
✅ Tối ưu hóa hiệu suất với prefetch và concurrent consumers  

### 5. DynamoDB Optimization (Tối ưu cho DynamoDB)
✅ Enhanced Client pattern  
✅ GSI queries cho hiệu suất cao  
✅ Batch operations cho xử lý hàng loạt  

### 6. Analytics & Insights (Phân tích thông minh)
✅ Thống kê tiến độ theo thời gian  
✅ Phát hiện xu hướng học tập  
✅ Đề xuất cải thiện dựa trên dữ liệu  
✅ Báo cáo chi tiết theo từng skill  


### Documentation
- **API Docs**: Swagger/OpenAPI specification
- **Architecture Docs**: System design documents
- **Runbooks**: Operational procedures

---

**© 2024 IUH E-Learning English Platform - Progress Tracking Service**