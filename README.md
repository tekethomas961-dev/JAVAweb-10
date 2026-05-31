# JWT Permission Demo

Spring Boot + Spring Security + JWT + MyBatis + MySQL simple permission management demo.

## Features

- Username/password login with BCrypt password storage.
- Stateless JWT access token and refresh token.
- Role based access control with `ROLE_USER`, `ROLE_MODERATOR`, and `ROLE_ADMIN`.
- Method level authorization with `@PreAuthorize`.
- MyBatis annotation mappers and MySQL initialization scripts.

## Database

Create the database before starting the app:

```sql
CREATE DATABASE IF NOT EXISTS jwt_demo CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;
```

The app reads database settings from environment variables:

```powershell
$env:DB_URL = "jdbc:mysql://localhost:3306/jwt_demo?useSSL=false&serverTimezone=Asia/Shanghai&characterEncoding=utf8&allowPublicKeyRetrieval=true"
$env:DB_USERNAME = "root"
$env:DB_PASSWORD = "your_password"
```

Seed accounts are created on startup:

| Username | Password | Roles |
| --- | --- | --- |
| `admin` | `admin123` | `ROLE_ADMIN`, `ROLE_MODERATOR`, `ROLE_USER` |
| `user` | `user123` | `ROLE_USER` |

## Run

```powershell
mvn spring-boot:run
```

## API Examples

Login:

```http
POST http://localhost:8080/api/auth/login
Content-Type: application/json

{
  "username": "admin",
  "password": "admin123"
}
```

Use the returned token:

```http
GET http://localhost:8080/api/test/admin
Authorization: Bearer <access-token>
```

Refresh token:

```http
POST http://localhost:8080/api/auth/refreshtoken
Content-Type: application/json

{
  "refreshToken": "<refresh-token>"
}
```

Public and protected endpoints:

| Method | Path | Permission |
| --- | --- | --- |
| `GET` | `/api/test/all` | Public |
| `GET` | `/api/test/user` | USER / MODERATOR / ADMIN |
| `GET` | `/api/test/mod` | MODERATOR / ADMIN |
| `GET` | `/api/test/admin` | ADMIN |
| `GET` | `/api/users/me` | Authenticated |
| `GET` | `/api/users` | ADMIN |
| `POST` | `/api/users/{userId}/roles` | ADMIN |
| `DELETE` | `/api/users/{userId}/roles/{roleName}` | ADMIN |
| `GET` | `/api/roles` | ADMIN |

Assign a role:

```http
POST http://localhost:8080/api/users/2/roles
Authorization: Bearer <admin-access-token>
Content-Type: application/json

{
  "roleName": "ROLE_MODERATOR"
}
```
