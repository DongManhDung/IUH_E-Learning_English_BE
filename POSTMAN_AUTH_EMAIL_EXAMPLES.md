# Postman API Examples - Authentication với Email

## 1. Đăng nhập (Login) - Sử dụng Email
```json
POST /auth/authenticate
Content-Type: application/json

{
    "email": "student@example.com",
    "password": "password123"
}

// Response Success:
{
    "code": 1000,
    "message": "Success",
    "result": {
        "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
        "expiryTime": "2024-12-16T15:30:00.000Z"
    }
}

// Response Error - Email không tồn tại:
{
    "code": 1005,
    "message": "User not existed"
}

// Response Error - Sai mật khẩu:
{
    "code": 1008,
    "message": "Unauthenticated"
}
```

## 2. Kiểm tra Token (Token Introspection)
```json
POST /auth/introspect
Content-Type: application/json

{
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}

// Response:
{
    "code": 1000,
    "message": "Success",
    "result": {
        "valid": true
    }
}
```

## 3. Đăng xuất (Logout)
```json
POST /auth/logout
Content-Type: application/json
Authorization: Bearer {your_token_here}

{
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}

// Response:
{
    "code": 1000,
    "message": "Success"
}
```

## 4. Làm mới Token (Refresh Token)
```json
POST /auth/refresh
Content-Type: application/json

{
    "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9..."
}

// Response:
{
    "code": 1000,
    "message": "Success",
    "result": {
        "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
        "expiryTime": "2024-12-16T16:30:00.000Z"
    }
}
```

## 5. Test Cases cho Postman Collection

### Test Case 1: Login thành công
```javascript
// Pre-request Script
pm.environment.set("test_email", "admin@example.com");
pm.environment.set("test_password", "admin123");

// Test Script
pm.test("Login successful", function () {
    pm.response.to.have.status(200);
    const responseJson = pm.response.json();
    pm.expect(responseJson.code).to.eql(1000);
    pm.expect(responseJson.result.token).to.exist;
    
    // Lưu token cho các request tiếp theo
    pm.environment.set("auth_token", responseJson.result.token);
});
```

### Test Case 2: Login với email không tồn tại
```javascript
// Body:
{
    "email": "nonexistent@example.com",
    "password": "password123"
}

// Test Script
pm.test("Login with non-existent email should fail", function () {
    pm.response.to.have.status(400);
    const responseJson = pm.response.json();
    pm.expect(responseJson.code).to.eql(1005);
    pm.expect(responseJson.message).to.include("User not existed");
});
```

### Test Case 3: Login với sai mật khẩu
```javascript
// Body:
{
    "email": "admin@example.com",
    "password": "wrongpassword"
}

// Test Script
pm.test("Login with wrong password should fail", function () {
    pm.response.to.have.status(401);
    const responseJson = pm.response.json();
    pm.expect(responseJson.code).to.eql(1008);
    pm.expect(responseJson.message).to.include("Unauthenticated");
});
```

## 6. Postman Environment Variables

Tạo Environment với các biến sau:
- `base_url`: http://localhost:8081 (hoặc URL gateway của bạn)
- `test_email`: email test
- `test_password`: password test
- `auth_token`: (sẽ được set tự động sau khi login)

## 7. Postman Collection Setup

### Headers cho các request cần authentication:
```
Authorization: Bearer {{auth_token}}
Content-Type: application/json
```

### Dynamic Variables cho testing:
```javascript
// Random email for testing
const randomEmail = `test${Math.floor(Math.random() * 10000)}@example.com`;
pm.environment.set("random_email", randomEmail);

// Current timestamp
const timestamp = new Date().toISOString();
pm.environment.set("current_time", timestamp);
```

## 8. Workflow Testing Sequence

1. **Setup** → Set environment variables
2. **Register** → Tạo user mới (nếu cần)
3. **Login** → Đăng nhập với email
4. **Validate Token** → Kiểm tra token hợp lệ
5. **Use Protected APIs** → Test các API cần authentication
6. **Refresh Token** → Test refresh token
7. **Logout** → Đăng xuất
8. **Validate Logout** → Kiểm tra token đã bị vô hiệu

## 9. Error Handling Examples

### Email format không hợp lệ:
```json
{
    "email": "invalid-email-format",
    "password": "password123"
}

// Response:
{
    "code": 1003,
    "message": "Invalid email format"
}
```

### Token đã hết hạn:
```json
// Response:
{
    "code": 1008,
    "message": "Token expired"
}
```

### Token không hợp lệ:
```json
// Response:
{
    "code": 1008,
    "message": "Invalid token"
}
```

## 10. Sample User Data for Testing

```sql
-- Thêm user test vào database
INSERT INTO users (id, email, password, username, first_name, last_name, dob, created_date, modified_date) 
VALUES 
('user1', 'admin@example.com', '$2a$10$...', 'admin', 'Admin', 'User', '1990-01-01', NOW(), NOW()),
('user2', 'teacher@example.com', '$2a$10$...', 'teacher', 'Teacher', 'User', '1985-01-01', NOW(), NOW()),
('user3', 'student@example.com', '$2a$10$...', 'student', 'Student', 'User', '2000-01-01', NOW(), NOW());
```

Lưu ý: Password đã được hash bằng BCrypt với strength 10.