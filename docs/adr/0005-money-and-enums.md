# ADR 0005: Lưu Tiền bằng BIGINT VND, Trạng thái bằng VARCHAR và Thời gian UTC

- **Trạng thái**: Đã phê duyệt
- **Ngày**: 2026-12-08

## Bối cảnh

Nghiệp vụ nhà hàng tính tiền bằng đồng Việt Nam (VND nguyên), có nhiều trạng thái đơn/món/giao hàng dễ mở rộng theo tuần phát triển, và ghi nhận thời điểm đặt món/GPS trên nhiều thiết bị có thể lệch múi giờ.

## Quyết định

- **Tiền tệ**: Lưu kiểu `BIGINT` trong MySQL và `long` trong Java (đơn vị VND nguyên, không dùng `float`/`double`). `order_items.unit_price` lưu ảnh chụp giá tại thời điểm đặt để không bị sai lệch khi quản trị đổi giá món sau này.
- **Trạng thái / Enum**: Lưu kiểu `VARCHAR(30)` trong MySQL kết hợp `@Enumerated(EnumType.STRING)` trong JPA, **không dùng kiểu `ENUM` của MySQL**.
- **Thời gian**: Lưu UTC dạng `DATETIME(3)` trong MySQL và `java.time.Instant` trong Java; mọi service inject bean `Clock` (không gọi `Instant.now()` trực tiếp). Frontend hiển thị tiền bằng `Intl.NumberFormat('vi-VN')` và chuyển múi giờ sang `Asia/Ho_Chi_Minh`.

## Hệ quả

- **Tích cực**: Tuyệt đối không có lỗi làm tròn số thực khi cộng/trừ hóa đơn và đối soát ca; thêm giá trị enum mới không cần `ALTER TABLE`; logic thời gian (hết hạn token, rate limit, đặt bàn, khung giờ lấy) dễ kiểm thử định tính bằng `Clock.fixed`.
- **Đánh đổi**: Ràng buộc tập giá trị enum được kiểm soát ở tầng ứng dụng Java thay vì constraint `ENUM` ở mức cột MySQL.
