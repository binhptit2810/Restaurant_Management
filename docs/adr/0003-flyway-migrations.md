# ADR 0003: Quản lý Schema bằng Flyway và Hibernate Validate

- **Trạng thái**: Đã phê duyệt
- **Ngày**: 2026-12-08

## Bối cảnh

Với 33 bảng và 7 thành viên cùng cập nhật tính năng, việc để Hibernate tự sinh bảng (`ddl-auto=update`) dễ tạo lệch kiểu cột, thiếu index/ràng buộc `UNIQUE` và không kiểm soát được lịch sử thay đổi schema.

## Quyết định

- Mọi thay đổi schema chỉ thực hiện thông qua các file SQL có phiên bản của **Flyway** (`flyway-core` + `flyway-mysql`) trong `backend/src/main/resources/db/migration/` (`V1` đến `V9` cho base; mọi thay đổi mới là `V{n+1}__mo_ta.sql`, không sửa file đã áp dụng).
- Dữ liệu mẫu chỉ đặt tại `db/seed/dev/V1000__dev_reference_data.sql` và chỉ nạp ở profile `dev`.
- Cấu hình cố định `spring.jpa.hibernate.ddl-auto=validate` và `spring.jpa.open-in-view=false`.

## Hệ quả

- **Tích cực**: Mọi lệch schema giữa SQL migration và JPA entity đều bị phát hiện ngay lúc khởi động hoặc khi chạy `./mvnw verify`; lịch sử DB minh bạch và tái tạo được từ đầu bất kỳ lúc nào.
- **Đánh đổi**: Thành viên phải cẩn thận không chỉnh sửa file `V*` đã commit lên nhánh chung (nếu sửa sẽ gây lỗi checksum của Flyway).
