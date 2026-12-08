# Checklist thêm tính năng / module mới — RestaurantHub

Mọi thành viên khi triển khai một tính năng mới thực hiện đúng theo 9 bước tuần tự dưới đây để không phá vỡ kiến trúc Modular Monolith và đảm bảo test pass.

## 1. Database Migration (Flyway)
- Không bao giờ sửa các file `V1`–`V9` đã áp dụng.
- Nếu cần thêm bảng, cột hoặc index mới, tạo file tiếp theo `backend/src/main/resources/db/migration/V{n+1}__mo_ta_ngan.sql`.
- Tuân thủ quy tắc schema (`docs/database.md`): `ENGINE=InnoDB`, `utf8mb4_unicode_ci`, `DATETIME(3)` UTC, `BIGINT` cho tiền VND, `VARCHAR(30)` cho trạng thái, `ON DELETE RESTRICT`.

## 2. Domain & Entity JPA
- Đặt entity và enum trong `vn.restauranthub.modules.<module>.domain`.
- Kế thừa `BaseEntity`, `VersionedBaseEntity` (nếu cần optimistic locking `@Version`), hoặc `AppendOnlyEntity` (nếu là bảng nhật ký chỉ ghi thêm).
- Dùng `@Enumerated(EnumType.STRING)` cho mọi cột enum.
- Dùng scalar `Long` ID cho khóa ngoại trỏ sang bảng của module khác (không import entity của module khác).

## 3. Repository
- Tạo Spring Data JPA repository trong `vn.restauranthub.modules.<module>.repository`.
- Giữ repository nội bộ trong module; tuyệt đối không gọi repository từ Controller hoặc từ module khác.

## 4. Service (Use case & Giao dịch)
- Đặt service trong `vn.restauranthub.modules.<module>.service`.
- Dùng constructor injection (cấm `@Autowired` trên field).
- Gắn `@Transactional` cho nghiệp vụ ghi và `@Transactional(readOnly = true)` cho thao tác đọc.
- Inject `Clock` thay cho `Instant.now()`.
- Ném `BusinessException(ErrorCode, message)` khi vi phạm quy tắc nghiệp vụ.
- Không ghi mật khẩu, token, OTP vào log; hạn chế log số điện thoại, địa chỉ và tọa độ GPS.
- Nếu module khác cần gọi dữ liệu/nghiệp vụ, định nghĩa interface facade + DTO `record` trong `modules.<module>.api` (hoặc sự kiện trong `modules.<module>.event`).

## 5. Controller & DTO (`record`)
- Đặt controller và request/response dạng Java `record` trong `vn.restauranthub.modules.<module>.api`.
- Không chứa logic nghiệp vụ trong controller và không trả trực tiếp JPA `@Entity`.
- Gắn `@Tag(name = "<Module>")` cho OpenAPI, `@Valid` cho request body, và `@PreAuthorize("hasRole(...)")` / `hasAnyRole(...)` để kiểm tra quyền ở backend.

## 6. Kiểm thử (Backend & Frontend)
- Viết unit test cho logic nghiệp vụ phức tạp (tính tiền, ETA, khóa trùng, rate limit).
- Viết integration test kế thừa `AbstractIntegrationTest` (chạy MySQL 8.4 thật qua Testcontainers) kiểm tra cả luồng thành công, lỗi nghiệp vụ `ProblemDetail`, và phân quyền 401/403.
- Chạy `./mvnw verify` (Windows: `mvnw.cmd verify`) đảm bảo **ArchUnit**, **Flyway**, **`ddl-auto=validate`** và mọi test đều pass.
- Trên frontend, viết test Vitest/RTL cho luồng quan trọng và chạy `npm run lint`, `npm run test`, `npm run build`.

## 7. Cập nhật tài liệu
- Cập nhật `docs/database.md` nếu có bảng/cột/index mới.
- Khởi động backend dev và làm mới `docs/api/openapi.json` từ `http://localhost:8080/v3/api-docs`.
- Ghi quyết định thiết kế quan trọng vào `docs/decisions.md` (hoặc tạo thêm file ADR nếu ảnh hưởng toàn hệ thống).

## 8. Feature Flag (`app.features`)
- Gắn `@ConditionalOnProperty(prefix = "app.features", name = "<ten-co>", havingValue = "true")` lên controller/service của tính năng nâng cao đang phát triển.
- Giữ mặc định `false` trong `application.yml`, chỉ bật `true` trong `application-dev.yml` khi tính năng đã chạy ổn định và có test đầy đủ.

## 9. Commit & Pull Request
- Xóa các comment `// TODO(<module>)` tương ứng đã hoàn thành.
- Commit theo Conventional Commits (`feat(<module>): ...`, `fix(<module>): ...`, `test(<module>): ...`, `docs: ...`) trên nhánh nhánh tính năng tách từ `develop`.
