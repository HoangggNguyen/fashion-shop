# Tài liệu dự án Fashion Shop

Bộ tài liệu mô tả mục tiêu sản phẩm, kiến trúc, công nghệ, mô hình dữ liệu, nghiệp vụ và design pattern. Đặc tả chức năng đầy đủ ở [`../SPEC.md`](../SPEC.md); hướng dẫn kỹ thuật tổng quát ở [`../RULES.md`](../RULES.md).

## Mục lục

1. [Tổng quan dự án](01-project-overview.md)
2. [Kiến trúc hệ thống](02-architecture.md)
3. [Công nghệ](03-technology-stack.md)
4. [Nghiệp vụ và luồng xử lý](04-business-processes.md)
5. [Database và mô hình dữ liệu](05-data-model.md)
6. [Design patterns](06-design-patterns.md)

## Trạng thái triển khai

Đây là tài liệu về dự án đang phát triển. Gateway, auth và catalog có một phần code hoạt động; các service inventory, cart, promotion, order, payment, notification vẫn là khung, chưa thực hiện luồng end-to-end. Phần mô tả những service đó là thiết kế dự kiến theo SPEC.

Hướng dẫn chạy: [backend](../backend/README.md) · [frontend](../front-end/README.md).
