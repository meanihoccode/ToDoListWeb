# 📝 To-Do List Application

Ứng dụng quản lý công việc với hệ thống đăng ký/đăng nhập sử dụng JWT.

## 🚀 Công nghệ sử dụng

### Backend
- Java 17
- Spring Boot 3.2.1
- Spring Security (JWT Authentication)
- Spring Data JPA
- H2 Database (Demo) / MySQL (Production)
- Lombok

### Frontend
- HTML5
- CSS3 (Responsive Design)
- JavaScript (Vanilla - Fetch API)

## 📁 Cấu trúc Project

```
ToDoList/
├── src/
│   ├── main/
│   │   ├── java/com/example/todolist/
│   │   │   ├── controller/      # REST Controllers
│   │   │   ├── dto/             # Data Transfer Objects
│   │   │   ├── entity/          # JPA Entities
│   │   │   ├── exception/       # Exception Handlers
│   │   │   ├── repository/      # JPA Repositories
│   │   │   ├── security/        # Security Configuration
│   │   │   ├── service/         # Business Logic
│   │   │   └── ToDoListApplication.java
│   │   └── resources/
│   │       ├── static/
│   │       │   ├── css/style.css
│   │       │   ├── js/app.js
│   │       │   └── index.html
│   │       └── application.properties
│   └── test/
├── database/
│   └── schema.sql               # MySQL Schema
├── build.gradle
└── README.md
```

## ⚙️ Cài đặt và Chạy

### Yêu cầu
- JDK 17 trở lên
- Gradle (hoặc sử dụng Gradle Wrapper)

### 1. Chạy với H2 Database (Demo - Mặc định)

```bash
# Windows (PowerShell) - QUAN TRỌNG: phải thêm .\ phía trước
.\gradlew.bat bootRun

# Windows (Command Prompt)
gradlew.bat bootRun

# Linux/Mac
./gradlew bootRun
```

Ứng dụng sẽ chạy tại: http://localhost:8080

H2 Console: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:todolistdb`
- Username: `sa`
- Password: (để trống)

### 2. Chạy với MySQL (Production)

#### Bước 1: Tạo Database MySQL
```sql
CREATE DATABASE todolist_db;
```

Hoặc chạy file `database/schema.sql`

#### Bước 2: Cấu hình MySQL trong `application.properties`

Comment các dòng H2 và uncomment các dòng MySQL:

```properties
# Comment H2 configuration
# spring.datasource.url=jdbc:h2:mem:todolistdb
# ...

# Uncomment MySQL configuration
spring.datasource.url=jdbc:mysql://localhost:3306/todolist_db?useSSL=false&serverTimezone=UTC&allowPublicKeyRetrieval=true
spring.datasource.username=root
spring.datasource.password=your_password
spring.datasource.driver-class-name=com.mysql.cj.jdbc.Driver
spring.jpa.database-platform=org.hibernate.dialect.MySQLDialect
spring.jpa.hibernate.ddl-auto=update
```

#### Bước 3: Chạy ứng dụng
```bash
gradlew.bat bootRun
```

## 📚 API Documentation

### Authentication APIs

#### Đăng ký
```
POST /api/auth/register
Content-Type: application/json

{
    "username": "user1",
    "password": "123456"
}

Response:
{
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "username": "user1",
    "message": "Đăng ký thành công!"
}
```

#### Đăng nhập
```
POST /api/auth/login
Content-Type: application/json

{
    "username": "user1",
    "password": "123456"
}

Response:
{
    "token": "eyJhbGciOiJIUzI1NiJ9...",
    "username": "user1",
    "message": "Đăng nhập thành công!"
}
```

### Todo APIs (Yêu cầu Authorization Header)

#### Lấy danh sách todos
```
GET /api/todos
GET /api/todos?filter=all
GET /api/todos?filter=active
GET /api/todos?filter=completed

Headers:
Authorization: Bearer <token>

Response:
[
    {
        "id": 1,
        "title": "Học Spring Boot",
        "completed": false,
        "createdAt": "2026-01-11T10:00:00",
        "updatedAt": "2026-01-11T10:00:00"
    }
]
```

#### Thêm todo mới
```
POST /api/todos
Headers:
Authorization: Bearer <token>
Content-Type: application/json

{
    "title": "Công việc mới"
}

Response:
{
    "id": 1,
    "title": "Công việc mới",
    "completed": false,
    "createdAt": "2026-01-11T10:00:00",
    "updatedAt": "2026-01-11T10:00:00"
}
```

#### Cập nhật todo
```
PUT /api/todos/{id}
Headers:
Authorization: Bearer <token>
Content-Type: application/json

{
    "title": "Tiêu đề mới",
    "completed": true
}
```

#### Toggle trạng thái hoàn thành
```
PATCH /api/todos/{id}/complete
Headers:
Authorization: Bearer <token>
```

#### Xóa todo
```
DELETE /api/todos/{id}
Headers:
Authorization: Bearer <token>
```

## 🔐 Bảo mật

- Password được mã hóa bằng BCrypt
- JWT Token có thời hạn 24 giờ
- Mỗi user chỉ có thể thao tác với todos của mình
- Các API todos yêu cầu xác thực

## 🎨 Tính năng

### Xác thực
- [x] Đăng ký tài khoản
- [x] Đăng nhập
- [x] Đăng xuất
- [x] Lưu token trong localStorage

### Todo Management
- [x] Thêm công việc mới
- [x] Sửa công việc
- [x] Xóa công việc
- [x] Đánh dấu hoàn thành/chưa hoàn thành
- [x] Lọc theo trạng thái (All/Active/Completed)

### Giao diện
- [x] Responsive Design
- [x] Animation mượt mà
- [x] Toast notification
- [x] Modal chỉnh sửa
- [x] Task hoàn thành có hiệu ứng gạch ngang

## 📝 License

MIT License

## 👨‍💻 Author

Full-Stack Developer

