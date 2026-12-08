# ADR 0001: Kiến trúc Modular Monolith với 17 Module

- **Trạng thái**: Đã phê duyệt
- **Ngày**: 2026-12-08

## Bối cảnh

Nhóm gồm 7 thành viên phát triển song song hệ thống quản lý nhà hàng trong 4 tuần (17 miền nghiệp vụ, 33 bảng dữ liệu). Nếu tách thành microservices ngay từ đầu sẽ phát sinh chi phí vận hành cao (service discovery, giao dịch phân tán, đồng bộ schema); ngược lại nếu viết monolith phân tầng phẳng truyền thống thì các thành viên sẽ dễ sửa đụng code nhau và tạo phụ thuộc chằng chịt.

## Quyết định

Áp dụng kiến trúc **Modular Monolith** trong một ứng dụng Spring Boot duy nhất (`vn.restauranthub.modules.<module>`), chia thành 17 module theo quyền sở hữu bảng dữ liệu rõ ràng:
- Mỗi module gồm 5 package con: `api/`, `service/`, `domain/`, `repository/`, `event/` và một file `package-info.java` nêu trách nhiệm, bảng sở hữu và người phụ trách.
- Giao tiếp liên module chỉ được phép thông qua `api` (facade/DTO record) hoặc `event`, tuyệt đối cấm import `domain`, `repository`, `service` của module khác.
- Kiểm tra tự động bằng **ArchUnit** trong `ArchitectureTest` ở mỗi lần `./mvnw verify`.

## Hệ quả

- **Tích cực**: Triển khai đơn giản (1 backend + 1 DB), giao dịch ACID cục bộ dễ kiểm soát, 7 thành viên phát triển song song ít xung đột merge, giữ sẵn ranh giới sạch nếu sau này cần tách dịch vụ.
- **Đánh đổi**: Khóa ngoại liên module trong entity JPA dùng scalar `Long` ID thay vì `@ManyToOne` xuyên module, đòi hỏi quy ước nhất quán khi truy vấn nối nhiều module (sử dụng facade `api` hoặc truy vấn đọc tổng hợp ở module `report`).
