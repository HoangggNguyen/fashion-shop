# Fashion Shop Frontend

Frontend có hai ứng dụng Vite độc lập: cửa hàng cho khách hàng `customer-web` và trang quản trị `admin-web`. Cả hai dùng React/TypeScript và chia sẻ package `packages/core`.

> Backend hiện mới triển khai một phần auth/catalog; các service cart/order/payment… chưa hoàn thiện. Vì vậy một số màn hình có dữ liệu demo hoặc chưa gọi được API nghiệp vụ. Xem [backend README](../backend/README.md) và [tài liệu dự án](../reame/README.md).

## 1. Yêu cầu

- Node.js 20 LTS khuyến nghị (Node 18.18+ đáp ứng Vite 5), npm.
- Backend Gateway tại `http://localhost:8080` nếu cần dữ liệu API.
- Docker/MySQL chỉ cần khi chạy backend. Frontend không tự tạo database.

```powershell
node --version
npm --version
```

## 2. Cài đặt

Chạy từ `fashion-shop/front-end`:

```powershell
npm install
```

Npm workspace sẽ cài dependencies của hai app và `packages/core` theo `package-lock.json`.

## 3. Cấu hình API

Shared HTTP client mặc định gọi `http://localhost:8080/api/v1`. Muốn đổi, tạo file `customer-web/.env.local` và/hoặc `admin-web/.env.local`:

```dotenv
VITE_API_URL=http://localhost:8080/api/v1
```

Khởi động lại Vite sau khi chỉnh env. Gateway cần cho phép CORS từ `http://localhost:5173` (customer) và `http://localhost:5174` (admin). Cấu hình hiện tại mặc định origin `5173`; thêm `5174` vào gateway khi cần dùng admin web.

## 4. Chạy ứng dụng

Trong terminal thứ nhất tại `front-end`:

```powershell
npm run dev:customer
```

Mở [http://localhost:5173](http://localhost:5173). Terminal thứ hai:

```powershell
npm run dev:admin
```

Mở [http://localhost:5174](http://localhost:5174). Hai app có thể chạy đồng thời. Admin login mặc định sau khi auth-service seed user: `admin@fashionshop.vn` / `Admin@123`.

### Chạy đầy đủ local

1. Tại root repo, tạo env `Copy-Item .env.example .env` nếu chưa có.
2. Mở Docker Desktop, rồi chạy `docker compose up -d mysql`.
3. Làm theo [backend README](../backend/README.md): tạo schema, build backend, chạy auth/catalog và gateway.
4. Tại `front-end`, chạy `npm install` (một lần) và mở hai dev server như trên.

## 5. Tạo database

Frontend không tạo DB hay bảng. Việc tạo database thuộc backend; các lệnh dưới đây được đặt tại `fashion-shop`:

```powershell
Copy-Item .env.example .env
docker compose up -d mysql
docker compose ps
```

Compose khởi chạy MySQL 8.4 trên port `3306`. `scripts/init-mysql.sql` tạo các database `auth_db`, `catalog_db`, `inventory_db`, `cart_db`, `promotion_db`, `order_db`, `payment_db`, `notification_db` và user `shop_user` khi named volume được tạo lần đầu.

Để tạo bảng nghiệp vụ, cần chạy auth-service và catalog-service: Liquibase tự chạy XML changelog lúc startup. Hiện migration có cho `auth_db` (users, tokens, addresses) và `catalog_db` (categories, brands, products, variants, images, reviews, wishlist). Sáu schema còn lại đang rỗng do service tương ứng chưa có migration.

Xác minh DB từ PowerShell:

```powershell
docker exec -it fashion-shop-mysql mysql -uroot -p
```

Nhập mật khẩu `MYSQL_ROOT_PASSWORD`, rồi trong prompt MySQL:

```sql
SHOW DATABASES;
USE auth_db; SHOW TABLES;
USE catalog_db; SHOW TABLES;
EXIT;
```

Reset database (xóa dữ liệu local) và hướng dẫn lỗi MySQL/Liquibase nằm trong phần database của [backend README](../backend/README.md).

## 6. Build, test

```powershell
npm run build
npm test
```

## Swagger / OpenAPI cho API frontend

Frontend gọi backend qua Gateway. Khi Gateway và service tương ứng đang chạy, xem endpoint/schema và thử API tại [Swagger UI](http://localhost:8080/swagger-ui.html). Chọn nhóm Auth, Catalog, Inventory, Promotions hoặc Orders; lấy JWT từ đăng nhập rồi dùng **Authorize** để gọi các endpoint cần đăng nhập/quản trị. Swagger chỉ liệt kê endpoint backend đã triển khai; một số màn hình gọi API chưa có controller tương ứng.

Build lần lượt shared core, customer, admin; test chạy Vitest cho hai app. Có thể build riêng:

```powershell
npm run build --workspace customer-web
npm run build --workspace admin-web
```

## 7. Cấu trúc và pattern

```text
front-end/
├── customer-web/       # storefront, port 5173
├── admin-web/          # admin dashboard/modules, port 5174
└── packages/core/      # API client, auth/cart store, adapters và pattern dùng chung
```

`packages/core` có HTTP envelope/refresh interceptor, auth store, cart store, `CatalogApiAdapter`, `CheckoutFacade`, payment Strategy (COD/VNPay) và factory thuộc tính sản phẩm. Các màn hình cần API của service chưa triển khai sẽ chưa hoạt động trọn vẹn.
