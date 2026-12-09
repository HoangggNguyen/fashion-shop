# 05 · Database và mô hình dữ liệu

## Nguyên tắc

- MySQL 8.4 là database local, chạy trong Docker Compose.
- Database/schema tách theo service; không có foreign key xuyên database.
- `scripts/init-mysql.sql` tạo schema/user; Liquibase của service tạo bảng.
- Auth và catalog dùng JPA `ddl-auto: validate`; schema được quản lý bởi XML changeset.
- Service khác chưa có changelog, nên các schema tương ứng chỉ là database rỗng.

## Database và bảng mục tiêu

| Database | Bảng theo SPEC | Trạng thái |
|---|---|---|
| `auth_db` | users, refresh_tokens, password_reset_tokens, addresses | Liquibase đã tạo |
| `catalog_db` | categories, brands, products, product_variants, product_images, reviews, wishlist_items | Liquibase đã tạo |
| `inventory_db` | stocks, stock_reservations, stock_movements | Chưa có migration |
| `cart_db` | carts, cart_items | Chưa có migration |
| `promotion_db` | coupons, coupon_usages | Chưa có migration |
| `order_db` | orders, order_items, order_status_history, outbox_events | Chưa có migration |
| `payment_db` | payments | Chưa có migration |
| `notification_db` | notifications | Chưa có migration |

Mô tả cột/constraint chi tiết theo service nằm trong [`../SPEC.md`](../SPEC.md), đặc biệt mục 4. Mô hình trên cho service chưa triển khai là thiết kế mục tiêu, không phải bảng đã có trong database.

## Liên hệ giữa các domain

- `auth_db.users.id` là định danh người dùng; các domain khác giữ `user_id` như reference logic.
- Catalog sở hữu product/variant; inventory tham chiếu `variant_id` và lưu SKU.
- Cart giữ variant/quantity, không giữ price.
- Order lưu snapshot thông tin sản phẩm để lịch sử đơn không đổi sau khi catalog cập nhật.
- Payment tham chiếu `order_no`; notification giữ user/order context cần gửi.

## Tạo database local

Root repo: `Copy-Item .env.example .env`, sau đó `docker compose up -d mysql`. Khi auth/catalog chạy lần đầu, Liquibase tạo bảng. Hướng dẫn đầy đủ lệnh MySQL, kiểm tra bảng và reset volume ở [backend README](../backend/README.md).
