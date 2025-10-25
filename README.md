# Common Security

A Spring Boot-based security framework providing comprehensive authentication, authorization, and audit logging capabilities with JWT token management and multi-factor authentication support.

## Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Technology Stack](#technology-stack)
- [Prerequisites](#prerequisites)
- [Installation & Setup](#installation--setup)
- [Database Configuration](#database-configuration)
- [API Documentation](#api-documentation)
- [Security Features](#security-features)
- [Project Structure](#project-structure)
- [Configuration](#configuration)
- [Running the Application](#running-the-application)
- [Testing](#testing)
- [Contributing](#contributing)

## Overview

Common Security is a robust, enterprise-grade security solution built with Spring Boot 3.3.4 and Java 21. It provides a complete authentication and authorization system with role-based access control (RBAC), JWT token management, multi-factor authentication (MFA), and comprehensive audit logging.

## Features

- 🔐 **JWT Authentication** - Secure token-based authentication
- 👥 **Role-Based Access Control (RBAC)** - Fine-grained permission management
- 🔑 **Multi-Factor Authentication (MFA)** - Google Authenticator integration
- 📝 **Audit Logging** - Complete audit trail of user actions
- 🔒 **Password Security** - BCrypt password encoding
- 📧 **Email Notifications** - User registration and password reset emails
- 🔄 **Token Refresh** - Automatic token refresh mechanism
- 📊 **API Documentation** - Interactive Swagger UI
- 🗄️ **Database Integration** - JPA/Hibernate with H2 (development) support

## Technology Stack

- **Java**: 21
- **Spring Boot**: 3.3.4
- **Spring Security**: 6.x
- **Spring Data JPA**: 3.x
- **JWT**: jjwt 0.12.6
- **Database**: H2 (development), PostgreSQL/MySQL (production ready)
- **API Documentation**: SpringDoc OpenAPI 2.6.0
- **Build Tool**: Gradle 8.x
- **Testing**: JUnit 5

## Prerequisites

- Java 21 or higher
- Gradle 8.x (or use included Gradle wrapper)
- Git

## Installation & Setup

### 1. Clone the Repository

```bash
git clone <repository-url>
cd common-security

### 2. Database Configuration

The application supports both H2 (for development) and production databases (PostgreSQL/MySQL).

#### H2 Database (Development)
- URL: `jdbc:h2:mem:testdb`
- Username: `sa`
- Password: `(empty)`

#### Production Database
Configure your database connection in `application-prod.properties`:
```
spring.datasource.url=jdbc:postgresql://localhost:5432/common_security
spring.datasource.username=your_username
spring.datasource.password=your_password
spring.jpa.hibernate.ddl-auto=update
```

### 3. Build and Run

```bash
./gradlew build
./gradlew bootRun
```

Or using the Gradle wrapper:
```bash
./gradlew clean build
java -jar build/libs/common-security-0.0.1-SNAPSHOT.jar
```

## API Documentation

Interactive API documentation is available at:
- **Swagger UI**: `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON**: `http://localhost:8080/v3/api-docs`

## Security Features

### Authentication Endpoints
- `POST /api/auth/register` - User registration
- `POST /api/auth/login` - User login
- `POST /api/auth/refresh` - Token refresh
- `POST /api/auth/mfa/setup` - MFA setup
- `POST /api/auth/mfa/verify` - MFA verification

### Protected Endpoints
All endpoints under `/api/secure/**` require valid JWT tokens:
- `GET /api/secure/users` - Get all users (ADMIN only)
- `GET /api/secure/profile` - Get user profile
- `PUT /api/secure/profile` - Update user profile

### Role-Based Access Control
- **USER**: Basic access to profile and settings
- **ADMIN**: Full access including user management
- **MODERATOR**: Content moderation privileges

## Project Structure

```
src/
├── main/
│   ├── java/com/example/commonsecurity/
│   │   ├── CommonSecurityApplication.java
│   │   ├── config/
│   │   │   ├── SecurityConfig.java
│   │   │   └── JwtConfig.java
│   │   ├── controller/
│   │   │   ├── AuthController.java
│   │   │   └── SecureController.java
│   │   ├── model/
│   │   │   ├── User.java
│   │   │   ├── Role.java
│   │   │   └── AuditLog.java
│   │   ├── repository/
│   │   │   ├── UserRepository.java
│   │   │   ├── RoleRepository.java
│   │   │   └── AuditLogRepository.java
│   │   ├── service/
│   │   │   ├── AuthService.java
│   │   │   ├── UserService.java
│   │   │   └── AuditService.java
│   │   ├── security/
│   │   │   ├── JwtAuthenticationFilter.java
│   │   │   └── JwtTokenProvider.java
│   │   └── util/
│   │       └── MfaUtil.java
│   └── resources/
│       ├── application.properties
│       ├── application-prod.properties
│       └── data.sql
└── test/
    └── java/com/example/commonsecurity/
        ├── CommonSecurityApplicationTests.java
        └── controller/
            └── AuthControllerTest.java
```

## Configuration

### Application Properties
Key configuration properties in `application.properties`:
```
# JWT Configuration
jwt.secret=common-security-secret-key
jwt.expiration=86400000

# Email Configuration
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=your-email@gmail.com
spring.mail.password=your-app-password
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true

# MFA Configuration
mfa.issuer=CommonSecurity
```

### Environment-Specific Configurations
- Development: `application.properties`
- Production: `application-prod.properties`

## Running the Application

### Development Mode
```bash
./gradlew bootRun
```

### Production Mode
```bash
java -jar build/libs/common-security-0.0.1-SNAPSHOT.jar --spring.profiles.active=prod
```

## Testing

### Unit Tests
```bash
./gradlew test
```

### Test Coverage
- Controller layer tests
- Service layer tests
- Security configuration tests
- JWT token validation tests

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

