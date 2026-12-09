# 01 · Tổng quan dự án

## Mục tiêu

Fashion Shop là ứng dụng bán lẻ thời trang trực tuyến cho một cửa hàng, dùng VND. Hệ thống gồm storefront dành cho khách hàng và trang quản trị; backend chia miền nghiệp vụ thành các microservice.

## Vai trò

- **Guest:** xem danh mục/sản phẩm và tạo giỏ hàng cục bộ; đăng ký hoặc đăng nhập để dùng nghiệp vụ cá nhân.
- **Customer:** quản lý tài khoản, địa chỉ, giỏ, đơn hàng, thanh toán và đánh giá sản phẩm đã mua.
- **Admin:** quản lý catalog, kho, đơn hàng, coupon, người dùng và review.

## Các phần của hệ thống

1. **Customer web:** trang chủ, danh sách/chi tiết sản phẩm, giỏ hàng, checkout, tài khoản.
2. **Admin web:** dashboard và các khu vực quản lý.
3. **API Gateway:** điểm vào API, route, JWT, CORS và request ID.
4. **Domain services:** auth, catalog, inventory, cart, promotion, order, payment, notification.
5. **MySQL:** dữ liệu tách theo domain; Liquibase là công cụ quản lý thay đổi schema.

## Phạm vi

Đặc tả gồm COD và VNPay sandbox/mock, một cửa hàng và các chức năng bán hàng phổ biến. RabbitMQ/Kafka, Redis, social login, đa ngôn ngữ, multi-vendor, tích hợp hãng vận chuyển, tự động hoàn tiền và recommendation không nằm trong phạm vi ban đầu.

## Trạng thái hiện tại

Auth có register/login/refresh/logout và hồ sơ/địa chỉ. Catalog có API đọc cơ bản và CRUD sản phẩm. Gateway có routing/security. Các service còn lại và nhiều chức năng catalog/auth chưa hoàn thành. Xem [backend README](../backend/README.md) để biết chi tiết trạng thái.
