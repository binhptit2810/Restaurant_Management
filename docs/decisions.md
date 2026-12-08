# Quyết định kỹ thuật & Điểm điều chỉnh — RestaurantHub

## 1. Bổ sung so với tài liệu nghiệp vụ v2 (`docs/mo-ta-du-an.docx`)

Tài liệu nghiệp vụ v2 liệt kê **31 bảng** (27 bảng cốt lõi + 4 bảng nâng cao). Base project bổ sung **2 bảng** (tổng **33 bảng**) theo yêu cầu của đặc tả nền tảng:

1. **`refresh_tokens`** (module `auth`, tạo ở `V1__users_and_auth.sql`):
   - **Lý do**: Tài liệu v2 mục 6.9 yêu cầu *"làm mới access token qua API riêng; refresh token bị thu hồi khi đăng xuất"*. Để thu hồi và xoay vòng refresh token an toàn mà không lưu token gốc trong DB, cần bảng `refresh_tokens` lưu giá trị băm SHA-256 (`token_hash`), thời hạn (`expires_at`), thời điểm thu hồi (`revoked_at`) và token thay thế (`replaced_by_token_hash`).
2. **`restaurant_info`** (module `menu`, tạo ở `V3__menu_and_restaurant_info.sql`):
   - **Lý do**: Tài liệu v2 mục 4.5 yêu cầu khách hàng xem thông tin nhà hàng, bản đồ và giờ mở cửa. Lưu trong bảng riêng cho phép quản trị (`ADMIN`) cập nhật địa chỉ, tọa độ và giờ mở cửa trực tiếp mà không phải sửa code và build lại.

## 2. Các quyết định kỹ thuật trong Base Project

1. **Khóa ngoại liên module trong JPA Entity dùng scalar `Long` ID**:
   - MySQL vẫn khai báo đầy đủ ràng buộc `FOREIGN KEY ... ON DELETE RESTRICT` cho toàn bộ 33 bảng để đảm bảo toàn vẹn dữ liệu ở mức DB.
   - Ở tầng Java, entity thuộc module A không import entity thuộc module B mà lưu cột `Long` ID (ví dụ `orders.customerId`, `deliveries.assignedDriverId`). Giao tiếp đọc/ghi giữa hai module đi qua facade trong package `api/` (như `UserAccountFacade` cho `auth` → `user`). Điều này đảm bảo luật ArchUnit tuyệt đối chặt chẽ.
2. **Tách ràng buộc khóa ngoại `orders.voucher_id` sang `V8`**:
   - Theo thứ tự file migration cố định (`V4` tạo `orders`, `V8` tạo `vouchers`), cột `orders.voucher_id` được khai báo trong `V4` và khóa ngoại `fk_orders_voucher` được bổ sung bằng `ALTER TABLE` trong `V8` ngay sau khi tạo bảng `vouchers`.
3. **Dùng kiểu `TEXT` cho cột lưu chuỗi JSON (`audit_logs.before_state`, `after_state`, `idempotency_keys.response_body`)**:
   - Đảm bảo `spring.jpa.hibernate.ddl-auto=validate` trên Hibernate 6.6 + MySQL 8.4 hoạt động ổn định 100% không bị lệch kiểu JDBC giữa `JSON` và `VARCHAR`/`LONGVARCHAR`, vẫn lưu đầy đủ chuỗi JSON UTF-8 `utf8mb4`.
4. **Nạp `.env` tự động ở profile `dev` bằng `spring.config.import: optional:file:../.env[.properties]`**:
   - Giúp lệnh `cd backend && ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev` chạy được ngay trên cả PowerShell và bash mà không cần export thủ công từng biến.
   - Vẫn giữ nguyên quy tắc fail-fast: không đặt giá trị mặc định cho `${JWT_SECRET}`, `${MYSQL_PASSWORD}`, `${DEV_SEED_PASSWORD}` kèm kiểm tra `@NotBlank`; nếu thiếu trong cả `.env` lẫn biến môi trường hệ thống, ứng dụng sẽ từ chối khởi động.
   - Biến môi trường hệ thống (OS env / Docker Compose) luôn có độ ưu tiên cao hơn file `.env` nên sẵn sàng đóng gói container sau này mà không cần sửa code.
5. **Dùng `PageResponse<T>` (`common.web`) thay vì trả `org.springframework.data.domain.Page` trực tiếp**:
   - Tránh cảnh báo cấu trúc JSON không ổn định của `PageImpl` trong Spring Data 3.x và tạo schema OpenAPI gọn, nhất quán cho frontend (`content`, `page`, `size`, `totalElements`, `totalPages`, `first`, `last`).
6. **Maven Wrapper `3.3.4` chế độ `only-script`**:
   - Chỉ commit script `mvnw`, `mvnw.cmd` và file cấu hình `.mvn/wrapper/maven-wrapper.properties` (tự động tải Apache Maven `3.9.16` khi chạy lần đầu), không phải đưa file nhị phân `.jar` vào kho Git.
7. **Frontend dùng Tailwind CSS v4 (`@tailwindcss/vite`) và `react-leaflet` v5 với React 19**:
   - Theo hướng dẫn cài đặt chính thức hiện hành cho Vite + Tailwind CSS v4 (không cần `tailwind.config.js`/PostCSS cũ) và dùng `react-leaflet` `5.0.0` tương thích peer dependency chính thức với React `19.1`.
8. **Không thay đổi stack đã quy định**:
   - Giữ nguyên 100% công nghệ, cổng (`3307`, `8080`, `5173`), tên 17 module và cấu trúc thư mục theo yêu cầu đề bài.
9. **Cổng đăng nhập tách riêng cho từng trong 7 vai trò & phân quyền tạo tài khoản**:
   - Chỉ `CUSTOMER` được tự đăng ký tại `/register` (`POST /api/auth/register`).
   - Mỗi vai trò có trang đăng nhập riêng (`/login`, `/admin/login`, `/reception/login`, `/kitchen/login`, `/waiter/login`, `/cashier/login`, `/driver/login`). `POST /api/auth/login` hỗ trợ trường `expectedRole` (tùy chọn để giữ tương thích ngược với curl/Swagger): khi có `expectedRole`, backend bắt buộc tài khoản phải sở hữu vai trò tương ứng, nếu sai trả `403 ACCESS_DENIED` và không cấp token/cookie.
   - `ADMIN` quản lý danh sách và tạo tài khoản cho 6 vai trò nhân viên qua `GET/POST /api/admin/users` (`@PreAuthorize("hasRole('ADMIN')")`) và giao diện `/admin/users`; API từ chối tạo vai trò `CUSTOMER` (`422 BUSINESS_RULE_VIOLATED`).
