# Fashion Shop Backend

Hướng dẫn này dành cho Windows PowerShell. Backend đang được triển khai từng phần: auth và catalog có một phần nghiệp vụ và Liquibase; inventory/cart/promotion/order/payment/notification mới là khung Spring Boot. Chạy được tiến trình không có nghĩa mọi API đã hoàn chỉnh.

## Kiến trúc và cổng

Java 19, Maven multi-module, Spring Boot 3.3.5, Spring Cloud Gateway. `common` chứa API/error/security dùng chung.

| Module | Cổng | Database | Trạng thái hiện tại |
|---|---:|---|---|
| gateway | 8080 | — | Route, JWT, CORS, request id, chặn `/internal/**` |
| auth-service | 8081 | `auth_db` | Auth, profile, password, address, seed admin; Liquibase |
| catalog-service | 8082 | `catalog_db` | Product read, category/brand read, product CRUD cơ bản; Liquibase |
| inventory-service | 8083 | `inventory_db` | Khung, chưa có migration/nghiệp vụ kho |
| cart-service | 8084 | `cart_db` | Khung, chưa có migration/nghiệp vụ giỏ |
| promotion-service | 8085 | `promotion_db` | Khung, chưa có migration/coupon |
| order-service | 8086 | `order_db` | Khung, chưa có migration/order flow |
| payment-service | 8087 | `payment_db` | Khung, chưa có migration/payment flow |
| notification-service | 8088 | `notification_db` | Khung, chưa có migration/email flow |

## Yêu cầu

- JDK 19 (theo cấu hình Maven), Maven 3.9+.
- Docker Desktop đang chạy Docker Engine, Docker Compose v2.
- Cổng `3306`, `8080`–`8088` còn trống.

```powershell
java -version
mvn -version
docker version
docker compose version
```

`docker version` phải hiện cả Client và Server. Nếu thiếu Server, mở Docker Desktop và chờ Engine khởi động.

## Cấu hình môi trường

Từ thư mục gốc `fashion-shop`:

```powershell
Copy-Item .env.example .env
```

Giá trị local mặc định: MySQL user `shop_user`, password `shop_password`; admin `admin@fashionshop.vn` / `Admin@123`. Chỉnh `.env` nếu cần. Không sử dụng mật khẩu local mặc định trên môi trường triển khai thật.

Spring Boot không tự nạp `.env`. Trong **mỗi** cửa sổ PowerShell chạy service, nạp biến trước khi khởi động:

```powershell
Get-Content .env | Where-Object { $_ -match '^\s*[^#].*=' } | ForEach-Object {
  $parts = $_ -split '=', 2
  [Environment]::SetEnvironmentVariable($parts[0].Trim(), $parts[1].Trim(), 'Process')
}
```

Chạy lệnh này tại root repo; env chỉ áp dụng cho tiến trình được mở từ cửa sổ hiện tại.

## Tạo database MySQL

Tại root repo:

```powershell
docker compose up -d mysql
docker compose ps
```

Đợi MySQL có trạng thái `healthy`. Compose dùng image `mysql:8.4`, volume `fashion_shop_mysql`, port `3306`, và chạy `scripts/init-mysql.sql` khi tạo volume mới. Script tạo 8 database (`auth_db`, `catalog_db`, `inventory_db`, `cart_db`, `promotion_db`, `order_db`, `payment_db`, `notification_db`), user `shop_user` và grants.

Xác nhận database:

```powershell
docker exec -it fashion-shop-mysql mysql -uroot -p
```

Nhập mật khẩu `MYSQL_ROOT_PASSWORD` trong `.env`, rồi chạy:

```sql
SHOW DATABASES;
SHOW GRANTS FOR 'shop_user'@'%';
EXIT;
```

### Tạo bảng nghiệp vụ với Liquibase

Schema rỗng và bảng nghiệp vụ là hai bước khác nhau. Khi chạy auth-service, Liquibase đọc `auth-service/src/main/resources/db/changelog/db.changelog-master.xml` và tạo `users`, `refresh_tokens`, `password_reset_tokens`, `addresses` trong `auth_db`. Khi chạy catalog-service, Liquibase đọc changelog tương ứng và tạo `categories`, `brands`, `products`, `product_variants`, `product_images`, `reviews`, `wishlist_items` trong `catalog_db`.

Liquibase chạy tự động lúc app khởi động; không chạy các changeset bằng tay. MySQL giữ lịch sử trong `DATABASECHANGELOG`/`DATABASECHANGELOGLOCK`. Sáu service còn lại hiện chưa có migration; database của chúng vẫn rỗng.

Kiểm tra bảng sau khi chạy auth và catalog:

```powershell
docker exec -it fashion-shop-mysql mysql -ushop_user -p
```

Nhập `DB_PASSWORD`, rồi:

```sql
USE auth_db; SHOW TABLES;
USE catalog_db; SHOW TABLES;
EXIT;
```

### Reset MySQL

Lệnh sau xóa volume và **toàn bộ dữ liệu local**:

```powershell
docker compose down -v
docker compose up -d mysql
```

Script init chỉ chạy tự động trên volume mới. Thay `.env` hoặc `init-mysql.sql` sau lần đầu không tự áp dụng lại; cần reset volume hoặc cập nhật user/grant thủ công.

## Build

Tại `fashion-shop/backend`:

```powershell
mvn clean package
```

Lệnh chạy build/test toàn bộ Maven modules. Nếu chỉ muốn đóng gói bỏ qua test:

```powershell
mvn clean package -DskipTests
```

## Chạy service

Sau khi MySQL healthy, nạp `.env` trong từng cửa sổ terminal. Build từ `backend`, sau đó mở mỗi service trong một PowerShell riêng (đang đứng tại `fashion-shop/backend`):

```powershell
java -jar .\auth-service\target\auth-service-0.0.1-SNAPSHOT.jar
java -jar .\catalog-service\target\catalog-service-0.0.1-SNAPSHOT.jar
java -jar .\inventory-service\target\inventory-service-0.0.1-SNAPSHOT.jar
java -jar .\cart-service\target\cart-service-0.0.1-SNAPSHOT.jar
java -jar .\promotion-service\target\promotion-service-0.0.1-SNAPSHOT.jar
java -jar .\order-service\target\order-service-0.0.1-SNAPSHOT.jar
java -jar .\payment-service\target\payment-service-0.0.1-SNAPSHOT.jar
java -jar .\notification-service\target\notification-service-0.0.1-SNAPSHOT.jar
java -jar .\gateway\target\gateway-0.0.1-SNAPSHOT.jar
```

Để thử các API hiện có, tối thiểu chạy auth, catalog và gateway. URL upstream lấy từ env như `AUTH_URL`, `CATALOG_URL`, `INVENTORY_URL`… Gateway mặc định dùng localhost và các cổng trong bảng trên.

```powershell
Invoke-RestMethod http://localhost:8081/actuator/health
Invoke-RestMethod http://localhost:8082/actuator/health
Invoke-RestMethod http://localhost:8080/actuator/health
```

## Admin và API hiện có

### Swagger / OpenAPI

Khởi động gateway cùng các service cần xem, sau đó mở `http://localhost:8080/swagger-ui.html`. Đây là Swagger tập trung cho các API hiện có mà frontend gọi; chọn service trong danh sách ở góc trên bên phải. Nút **Authorize** nhận JWT từ API đăng nhập. Tài liệu JSON tập trung có thể lấy tại `/openapi/auth`, `/openapi/catalog`, `/openapi/inventory`, `/openapi/promotions` và `/openapi/orders`.

Swagger UI riêng của service cũng ở `http://localhost:<port>/swagger-ui.html`; JSON ở `/v3/api-docs`. Để thử API cần xác thực, dùng giao diện tập trung qua Gateway. Cart, payment và notification hiện chưa có controller nghiệp vụ nên chưa có endpoint Swagger.

Lần đầu auth-service chạy với database trống, `AdminSeed` tạo tài khoản từ `ADMIN_EMAIL`/`ADMIN_PASSWORD`, lưu mật khẩu BCrypt. Local mặc định là `admin@fashionshop.vn` / `Admin@123`.

```powershell
$body = @{ email = 'admin@fashionshop.vn'; password = 'Admin@123' } | ConvertTo-Json
Invoke-RestMethod -Method Post -Uri 'http://localhost:8080/api/v1/auth/login' -ContentType 'application/json' -Body $body
```

Auth hiện có register/login/refresh/logout, profile/password/address. Catalog hiện có GET `/api/v1/products`, GET `/api/v1/products/{slug}`, GET `/api/v1/categories`, GET `/api/v1/brands`, POST/PUT/DELETE sản phẩm dành cho ADMIN. Các chức năng mô tả trong SPEC nhưng chưa có code chưa thể gọi thành công.

## Xử lý lỗi thường gặp

- **Docker daemon unavailable:** bật Docker Desktop, chờ Engine rồi chạy lại Compose.
- **Access denied `shop_user`:** kiểm tra user/password trong `.env` khớp init SQL; init SQL không chạy lại trên volume cũ.
- **Không thấy bảng:** chỉ auth/catalog hiện có Liquibase; xem log khởi động service để đọc lỗi migration.
- **Admin login lỗi:** xác nhận auth kết nối `auth_db`, env đã nạp trước khi chạy, kiểm tra log seed.
- **502 ở gateway:** service đích chưa chạy hoặc URL upstream sai.
- **Port conflict:** giải phóng cổng hoặc đổi port và cập nhật route URL.
- **CORS admin:** gateway mặc định origin `5173`; cần cho phép thêm `http://localhost:5174` khi chạy admin web.
