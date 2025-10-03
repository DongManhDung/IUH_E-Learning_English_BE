# User Service - E-Learning English Platform

## 📖 Mô tả dự án

User Service là một microservice quan trọng trong hệ thống E-Learning English Platform, chịu trách nhiệm quản lý người dùng, xác thực, phân quyền và theo dõi tiến độ học tập. Dự án được xây dựng bằng Spring Boot với kiến trúc RESTful API.

## 🚀 Tính năng chính

### 1. **Quản lý người dùng (User Management)**
- ✅ Tạo tài khoản người dùng mới
- ✅ Cập nhật thông tin người dùng
- ✅ Thay đổi mật khẩu
- ✅ Phân trang danh sách người dùng
- ✅ Tìm kiếm và lọc người dùng

### 2. **Hệ thống xác thực (Authentication System)**
- ✅ Đăng nhập bằng username/password
- ✅ Đăng nhập OAuth2 với Google
- ✅ JWT Token-based authentication
- ✅ Refresh Token mechanism
- ✅ Introspect token validation
- ✅ Logout và invalidate token

### 3. **Hệ thống phân quyền (Authorization System)**
- ✅ Quản lý vai trò (Role Management)
- ✅ Quản lý quyền hạn (Permission Management)
- ✅ Role-based access control (RBAC)
- ✅ Fine-grained permission system

### 4. **Theo dõi tiến độ học tập (Learning Progress Tracking)**
- ✅ Theo dõi tiến độ học tập của người dùng
- ✅ Ghi nhận hoạt động học tập hàng ngày
- ✅ Thống kê ngày học liên tiếp (streak)
- ✅ Lưu trữ timestamp hoạt động cuối cùng

### 5. **Hệ thống Email & OTP**
- ✅ Gửi email OTP xác thực
- ✅ Xác minh OTP cho các tính năng bảo mật
- ✅ Template email tùy chỉnh
- ✅ SMTP configuration linh hoạt

## 🛠 Công nghệ sử dụng

### **Backend Framework & Core**
- **Spring Boot 3.5.5** - Framework chính
- **Java 17** - Ngôn ngữ lập trình
- **Gradle Kotlin DSL** - Build tool

### **Security & Authentication**
- **Spring Security 6.4.2** - Framework bảo mật
- **Spring OAuth2 Resource Server** - OAuth2 resource server
- **Spring OAuth2 Client** - OAuth2 client cho Google login
- **JWT (JSON Web Token)** - Token-based authentication
- **BCrypt** - Password hashing

### **Database & Persistence**
- **Spring Data JPA** - ORM framework
- **PostgreSQL** - Database chính
- **Hibernate** - JPA implementation

### **Communication & Integration**
- **Spring Boot Actuator** - Health check và monitoring
- **Spring Cloud OpenFeign** - Service-to-service communication
- **Spring Cloud Config** - Centralized configuration
- **RabbitMQ (AMQP)** - Message queue

### **Email & Notification**
- **Spring Boot Mail** - Email service
- **Gmail SMTP** - Email provider

### **Development & Productivity**
- **Lombok** - Boilerplate code reduction
- **MapStruct** - Object mapping
- **Spring Boot DevTools** - Development tools
- **Jackson** - JSON serialization/deserialization

### **Environment & Configuration**
- **Spring DotEnv** - Environment variables management
- **YAML Configuration** - Application configuration

### **Testing**
- **JUnit 5** - Testing framework
- **Spring Security Test** - Security testing utilities
- **Spring Boot Test** - Integration testing

## 🏗 Kiến trúc dự án

```
src/main/java/com/fit/userservice/
├── configuration/     # Cấu hình ứng dụng
├── constant/         # Các hằng số
├── controller/       # REST Controllers
│   ├── AuthenticationController.java
│   ├── OAuth2Controller.java
│   ├── UserController.java
│   ├── UserProgressController.java
│   ├── MailController.java
│   ├── RoleController.java
│   └── PermissionController.java
├── dto/             # Data Transfer Objects
├── entity/          # JPA Entities
│   ├── User.java
│   ├── UserProgress.java
│   ├── Role.java
│   ├── Permission.java
│   ├── InvalidatedToken.java
│   └── StudyDate.java
├── exception/       # Exception handling
├── mapper/          # MapStruct mappers
├── repository/      # JPA Repositories
├── service/         # Business logic services
│   ├── AuthenticationService.java
│   ├── OAuth2Service.java
│   ├── UserService.java
│   ├── UserProgressService.java
│   ├── OtpEmailService.java
│   ├── RoleService.java
│   └── PermissionService.java
├── utils/           # Utility classes
└── validator/       # Custom validators
```

## 📋 API Endpoints

### **Authentication APIs**
```
POST /user-service/api/auth/login          # Đăng nhập
POST /user-service/api/auth/introspect     # Xác thực token
POST /user-service/api/auth/refresh        # Làm mới token
POST /user-service/api/auth/logout         # Đăng xuất
```

### **OAuth2 APIs**
```
GET  /user-service/api/oauth/google/login     # Lấy Google OAuth URL
GET  /user-service/api/oauth/google/callback  # Google OAuth callback
POST /user-service/api/oauth/login            # OAuth login
```

### **User Management APIs**
```
POST /user-service/api/users               # Tạo người dùng
GET  /user-service/api/users               # Lấy danh sách người dùng
GET  /user-service/api/users/{id}          # Lấy thông tin người dùng
PUT  /user-service/api/users/{id}          # Cập nhật người dùng
PUT  /user-service/api/users/change-password # Đổi mật khẩu
```

### **User Progress APIs**
```
GET /user-service/api/progress/{userId}    # Lấy tiến độ học tập
```

### **Email APIs**
```
GET  /user-service/api/mail/sendOtp        # Gửi OTP qua email
POST /user-service/api/mail/verifyOtp      # Xác minh OTP
```

### **Role & Permission APIs**
```
GET /user-service/api/roles                # Quản lý vai trò
GET /user-service/api/permissions          # Quản lý quyền hạn
```

## ⚙️ Cấu hình môi trường

### **Environment Variables**
Tạo file `.env` trong thư mục gốc:

```env
# Database Configuration
DB_URL=jdbc:postgresql://localhost:5432/elearning_users
DB_USERNAME=your_db_username
DB_PASSWORD=your_db_password

# Mail Configuration
MAIL_USERNAME=your-email@gmail.com
MAIL_PASSWORD=your-app-password

# Google OAuth2
GOOGLE_CLIENT_ID=your-google-client-id
GOOGLE_CLIENT_SECRET=your-google-client-secret

# JWT Configuration
JWT_SECRET_KEY=your-jwt-secret-key
JWT_EXPIRATION=86400000

# RabbitMQ Configuration
RABBITMQ_HOST=localhost
RABBITMQ_PORT=5672
RABBITMQ_USERNAME=guest
RABBITMQ_PASSWORD=guest
```

### **Database Setup**
1. Cài đặt PostgreSQL
2. Tạo database: `elearning_users`
3. Cấu hình connection trong `application.yml`

## 🚀 Hướng dẫn chạy dự án

### **Yêu cầu hệ thống**
- Java 17+
- PostgreSQL 12+
- Gradle 7+
- RabbitMQ (tùy chọn)

### **Các bước chạy**

1. **Clone repository**
```bash
git clone <repository-url>
cd user-service
```

2. **Cấu hình environment variables**
```bash
# Tạo file .env với các biến môi trường cần thiết
cp .env.example .env
# Chỉnh sửa file .env với thông tin của bạn
```

3. **Chạy database**
```bash
# Khởi động PostgreSQL service
# Tạo database elearning_users
```

4. **Build và chạy ứng dụng**
```bash
# Build project
./gradlew build

# Chạy ứng dụng
./gradlew bootRun
```

5. **Kiểm tra health**
```bash
curl http://localhost:8001/actuator/health
```

## 📊 Database Schema

### **Các bảng chính:**
- `user` - Thông tin người dùng
- `role` - Vai trò trong hệ thống
- `permission` - Quyền hạn cụ thể
- `user_progress` - Tiến độ học tập
- `study_date` - Ngày học tập
- `invalidated_token` - Token bị vô hiệu hóa

## 🔐 Security Features

- **JWT Authentication** với access/refresh token
- **OAuth2 Integration** với Google
- **Role-based Access Control (RBAC)**
- **Password Encryption** với BCrypt
- **CORS Configuration** cho frontend
- **Token Blacklisting** khi logout

## 📈 Monitoring & Health Check

- **Spring Actuator** endpoints
- **Health check** cho database và external services
- **Metrics collection** sẵn sàng
- **Logging** với SLF4J và Logback

## 🤝 Contributing

1. Fork repository
2. Tạo feature branch (`git checkout -b feature/amazing-feature`)
3. Commit changes (`git commit -m 'Add amazing feature'`)
4. Push to branch (`git push origin feature/amazing-feature`)
5. Tạo Pull Request

## 📄 License

Dự án này được phát triển cho mục đích học tập tại Trường Đại học Công nghiệp TP.HCM (IUH).

## 📞 Contact

- **Developer:** Dương Văn Phấn
- **Email:** duongvanphanls@gmail.com
- **GitHub:** Phabdz

---

*Dự án này là một phần của hệ thống E-Learning English Platform, được phát triển như một đồ án tốt nghiệp.*