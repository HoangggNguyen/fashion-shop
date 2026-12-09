# 03 · Công nghệ dự án

## Backend

- Java 19, Maven multi-module.
- Spring Boot 3.3.5 cho service REST/Actuator.
- Spring Cloud Gateway làm API gateway.
- Spring Data JPA/Hibernate cho persistence của auth/catalog.
- Liquibase XML quản lý schema versioned; Hibernate `ddl-auto: validate` kiểm mapping.
- MySQL 8.4 qua Docker Compose.
- JJWT cho JWT; BCrypt cho băm mật khẩu.
- Lombok, MapStruct và Spring validation trong các module cần dùng.

## Frontend

- React 18 và TypeScript.
- Vite 5 cho dev server/build (customer 5173, admin 5174).
- React Router, TanStack Query và Axios.
- Tailwind CSS và stylesheet theo ứng dụng.
- Vitest cho test.
- npm workspaces chứa customer, admin và shared `packages/core`.

## Infrastructure & configuration

Docker Compose quản lý database local; không đóng gói toàn bộ service thành container ở cấu hình hiện tại. Environment variables cấu hình DB, JWT, internal token, service URLs, admin seed và VNPay. Spring Boot không tự nạp `.env`, cần export biến theo shell. `.env.example` chỉ là mẫu local.

## Convention

API prefix `/api/v1`; phản hồi dùng `ApiResponse`, danh sách dùng `PageResponse`; giá tiền tính bằng VND. Migration XML là nguồn chuẩn cho schema, không để Hibernate tự sửa database.
