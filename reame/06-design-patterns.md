# 06 · Design patterns

Pattern được chọn để giữ ranh giới rõ và thay thế được chính sách/tích hợp. Những pattern mô tả cho service skeleton là hướng triển khai mục tiêu theo SPEC.

## Backend

- **Layered Architecture:** Controller → Service → Repository. Auth/catalog đã có các lớp này ở mức cơ bản.
- **Repository:** Spring Data JPA interface tách persistence khỏi nghiệp vụ; hiện dùng trong auth/catalog.
- **Strategy:** thay thuật toán theo loại thanh toán (COD/VNPay/mock), coupon (percent/fixed/free shipping), shipping fee hoặc storage.
- **Factory/Registry:** chọn strategy dựa trên payment method, coupon type hoặc cấu hình.
- **Chain of Responsibility:** kiểm tra coupon theo chuỗi điều kiện; dừng và trả lý do tại điều kiện không đạt.
- **Saga + compensation:** Order điều phối cart/stock/coupon/payment; mỗi bước có hành động bù trừ.
- **State:** order state machine kiểm soát chuyển trạng thái và side effect.
- **Outbox:** lưu event trong cùng transaction nghiệp vụ, sau đó publisher gửi notification và retry.
- **Adapter:** service client chuẩn hóa request/response, auth nội bộ, timeout và error mapping.

Không nên thêm interface rỗng nếu hiện không có nhiều implementation hoặc boundary cần tách.

## Frontend

- **API Adapter:** `CatalogApiAdapter` chuyển Axios/API envelope thành dữ liệu app.
- **Facade:** `CheckoutFacade` gom preview và đặt đơn/idempotency thành một luồng cho UI.
- **Strategy:** `CodPaymentStrategy`, `VnPayPaymentStrategy` chọn hành vi thanh toán.
- **Factory:** `productAttributeView()` chọn panel thuộc tính theo loại sản phẩm.
- **Observable store:** auth/cart store phát cập nhật để React subscriber render; cart guest lưu localStorage.
- **Protected route/layout:** admin layout kiểm tra session/role trước khi hiển thị vùng quản trị.

Ví dụ frontend hiện nằm trong `front-end/packages/core/src/patterns.ts`, `auth-store.ts`, `cart-store.ts` và app admin.

## Kiểm thử khi hoàn thiện service

Ưu tiên test business rules: token rotation, coupon strategy/chain, inventory concurrency, state transition, saga compensation, VNPay signature/idempotency và UI states cho lỗi/loading/empty.
