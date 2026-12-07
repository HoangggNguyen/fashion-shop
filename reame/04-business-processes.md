# 04 · Nghiệp vụ và luồng xử lý

Các phần ghi “dự kiến” diễn giải SPEC; chỉ auth/catalog cơ bản hiện có implementation.

## Đăng ký, đăng nhập

1. Client gọi auth qua gateway.
2. Auth chuẩn hóa email, kiểm tra trùng, BCrypt password và tạo tài khoản CUSTOMER.
3. Đăng nhập trả access token và refresh token; refresh thay token cũ; logout revoke refresh token.
4. Gateway kiểm access JWT rồi chuyển user context tới service.
5. Admin được tạo lần đầu từ `ADMIN_EMAIL`/`ADMIN_PASSWORD`.

Profile, đổi mật khẩu và quản lý địa chỉ cũng có endpoint trong auth. Forgot/reset password và email chưa nối hoàn thiện.

## Duyệt sản phẩm

Frontend gọi catalog để lấy sản phẩm phân trang hoặc chi tiết theo slug. Theo mục tiêu, catalog còn có filter/sort, variant, ảnh, review, wishlist, category tree. Code hiện có đọc sản phẩm/category/brand cơ bản và CRUD sản phẩm cơ bản; thiếu nhiều tính năng nâng cao và seed catalog.

## Giỏ hàng và checkout (luồng dự kiến)

1. Cart lưu variant ID và số lượng, không lưu giá.
2. Cart đọc snapshot catalog và availability từ inventory để đánh dấu sản phẩm hết hàng/giá đổi.
3. Order tạo snapshot tên, SKU, màu, size, ảnh, giá và số lượng vào order items.
4. Checkout orchestration kiểm tra coupon, giữ hàng và khởi tạo payment.
5. Nếu bước sau thất bại, các bước trước được bù trừ bằng release coupon/stock.
6. Idempotency key giúp retry request không tạo đơn trùng.

Cart, inventory, promotion, order và payment hiện chưa có implementation end-to-end.

## Coupon và tồn kho (luồng dự kiến)

Coupon kiểm tra tồn tại, trạng thái, hạn sử dụng, minimum order và quota, rồi áp Discount Strategy. Reservation giữ hàng all-or-nothing; commit trừ kho, release trả phần reserved. Các chức năng này chưa có trong source.

## Đơn hàng, thanh toán, thông báo (luồng dự kiến)

Order state machine giới hạn chuyển trạng thái, lưu lịch sử và phát outbox event. COD ghi nhận thu tiền khi giao thành công; VNPay xác minh callback chữ ký và amount. Notification gửi email, retry lỗi. Những service này hiện là skeleton, chưa vận hành được các luồng trên.
