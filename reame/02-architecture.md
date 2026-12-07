# 02 · Kiến trúc hệ thống

## Sơ đồ kết nối

```text
Customer web :5173 ─┐
                    ├──> Gateway :8080 ──> services :8081–8088 ──> MySQL :3306
Admin web :5174 ────┘
```

| Module | Port | Trách nhiệm dự kiến |
|---|---:|---|
| Gateway | 8080 | Route API, verify JWT, context headers, CORS, block internal path |
| Auth | 8081 | User, authentication/session, profile, addresses |
| Catalog | 8082 | Category, brand, product, variant, image, review, wishlist |
| Inventory | 8083 | Stock, reservation, movement |
| Cart | 8084 | Cart và items, làm giàu thông tin khi đọc |
| Promotion | 8085 | Coupon validation/redemption |
| Order | 8086 | Checkout orchestration, order lifecycle, event outbox |
| Payment | 8087 | COD/VNPay và payment callbacks |
| Notification | 8088 | Email thông báo bất đồng bộ |

## Quyền sở hữu dữ liệu

Mỗi domain service sở hữu database/schema riêng, không tạo foreign key xuyên service. Service gọi nhau qua HTTP nội bộ; gateway không expose `/internal/**`. Auth phát hành JWT, gateway verify và chuyển user ID/roles trong các header do gateway tự set.

## Hạ tầng local

Docker Compose chỉ khởi động MySQL 8.4. Các ứng dụng Java chạy local, frontend chạy hai Vite dev server. Script MySQL tạo 8 database và user. Liquibase tạo bảng khi auth/catalog service khởi động; các database service khác đang rỗng do chưa có migration.

## Trạng thái source

Gateway có route/filter; auth và catalog có một phần REST/JPA/Liquibase. Inventory, cart, promotion, order, payment và notification mới là application skeleton. Sơ đồ thể hiện kiến trúc mục tiêu; không có nghĩa các luồng giữa tất cả service đã chạy.
