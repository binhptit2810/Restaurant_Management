# ADR 0002: Chạy MySQL 8.4 bằng Docker Desktop (Cổng Host 3307)

- **Trạng thái**: Đã phê duyệt
- **Ngày**: 2026-12-08

## Bối cảnh

Thành viên trong nhóm sử dụng cả Windows và macOS, nhiều máy đã cài sẵn MySQL/XAMPP trên cổng `3306` với phiên bản, charset và timezone khác nhau. Nếu dùng H2/SQLite cho test hoặc MySQL cài thẳng trên máy sẽ gây sai lệch collation tiếng Việt (`utf8mb4_unicode_ci`), kiểu thời gian `DATETIME(3)` và cú pháp SQL.

## Quyết định

- Sử dụng **MySQL 8.4** chính thức trong Docker Desktop qua `docker-compose.yml` với volume bền vững `restauranthub_mysql_data`, chuẩn hóa `--character-set-server=utf8mb4`, `--collation-server=utf8mb4_unicode_ci`, `--default-time-zone=+00:00`.
- Ánh xạ cổng host `3307` → container `3306` để tránh xung đột với MySQL mặc định `3306`.
- Toàn bộ test tích hợp chạy trên **MySQL 8.4 thật qua Testcontainers** (`@ServiceConnection`), tuyệt đối không dùng H2 hay SQLite.

## Hệ quả

- **Tích cực**: Mọi máy dev và CI chạy cùng một phiên bản MySQL `8.4`, đảm bảo tìm kiếm tiếng Việt không dấu, ràng buộc khóa ngoại và timezone UTC hoạt động giống hệt nhau; reset sạch DB chỉ bằng `docker compose down -v`.
- **Đánh đổi**: Yêu cầu mọi thành viên cài và bật Docker Desktop (WSL2 trên Windows) trước khi chạy dự án hoặc test tích hợp.
