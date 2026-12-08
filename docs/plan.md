# Kế hoạch triển khai Base Project — RestaurantHub

## 1. Mục tiêu

Xây dựng dự án nền tảng (base project) cho hệ thống quản lý nhà hàng **RestaurantHub** chạy ngay trên Windows và macOS, phục vụ 3 hình thức (**ăn tại bàn**, **đặt món đến lấy**, **đặt món giao tận nơi**) và 7 vai trò (**ADMIN**, **RECEPTIONIST**, **CHEF**, **WAITER**, **CASHIER**, **DELIVERY_DRIVER**, **CUSTOMER**). Kiến trúc phải đủ rõ ràng và kỷ luật để nhóm 7 thành viên phát triển song song 17 module và các tính năng nâng cao (6.1–6.16) mà không phải refactor lớn.

## 2. Công nghệ & Quy ước cốt lõi

- **Database**: MySQL 8.4 chạy trong Docker Desktop (volume bền vững `restauranthub_mysql_data`, host port `3307` → container port `3306`, charset `utf8mb4`, collation `utf8mb4_unicode_ci`, timezone UTC `+00:00`).
- **Backend**: Java 21, Maven Wrapper (`mvnw` / `mvnw.cmd`), Spring Boot 3.x mới nhất ổn định, Spring Web, Spring Data JPA (`open-in-view: false`, `ddl-auto: validate`), Spring Security (stateless JWT HS256 + refresh token cookie `httpOnly` + SHA-256 hash trong DB), Spring Validation, Actuator, Flyway (`flyway-core` + `flyway-mysql`), MySQL Connector/J, Spring WebSocket (STOMP), springdoc-openapi, JJWT, Testcontainers (MySQL), ArchUnit. Không dùng Lombok, không dùng MapStruct; DTO là Java `record`.
- **Frontend**: Node.js 22 LTS, Vite, React (stable mới nhất), TypeScript, React Router, TanStack Query, Axios, React Hook Form + Zod, Tailwind CSS, Leaflet + `react-leaflet`, `@stomp/stompjs`, ESLint, Prettier, Vitest + React Testing Library.
- **Quy ước kỹ thuật**:
  - Tiền lưu `BIGINT` / `long` (VND nguyên).
  - Trạng thái lưu `VARCHAR(30)` + `@Enumerated(EnumType.STRING)` (không dùng MySQL `ENUM`).
  - Thời gian lưu UTC `DATETIME(3)` / `Instant`, inject bean `Clock` trong service.
  - Optimistic locking (`@Version`) cho `orders`, `invoices`, `pickup_slots`, `vouchers`, `ingredients`, `dining_sessions`, `loyalty_accounts`.
  - Không xóa cứng dữ liệu lịch sử (`active` / `deleted_at` cho `menu_items`, `users`, `vouchers`).
  - Lỗi chuẩn hóa theo RFC 7807 `ProblemDetail` kèm `errorCode` từ enum `ErrorCode`.
- **Chiến lược Git**: Khởi tạo nhánh `main` cho commit nền tảng ban đầu và phát triển tuần tự từng phase trên nhánh `develop` theo Conventional Commits (`feat:`, `fix:`, `chore:`, `docs:`, `test:`), sau đó gộp (merge) kết quả hoàn thiện về `main` ở Phase 9.

## 3. Phân rã 17 Module & 33 Bảng cơ sở dữ liệu

| STT | Module | Bảng sở hữu | Phụ trách |
| --- | --- | --- | --- |
| 1 | `auth` | `refresh_tokens` | Thành viên 1 |
| 2 | `user` | `users`, `roles`, `user_roles` | Thành viên 1 |
| 3 | `table` | `restaurant_tables`, `dining_sessions`, `reservations` | Thành viên 1 |
| 4 | `menu` | `menu_categories`, `menu_items`, `restaurant_info` | Thành viên 2 |
| 5 | `order` | `orders`, `order_items`, `order_status_history`, `pickup_slots` | Thành viên 2 |
| 6 | `kitchen` | `kitchen_tickets` | Thành viên 3 |
| 7 | `payment` | `invoices`, `payments`, `refunds`, `shifts` | Thành viên 4 |
| 8 | `inventory` | `ingredients`, `recipes`, `stock_movements` | Thành viên 5 |
| 9 | `promotion` | `vouchers`, `voucher_usages` | Thành viên 5 |
| 10 | `report` | *(không có bảng riêng)* | Thành viên 5 |
| 11 | `delivery` | `delivery_zones`, `deliveries`, `delivery_locations` | Thành viên 6 |
| 12 | `loyalty` | `loyalty_accounts`, `loyalty_transactions` | Thành viên 2 |
| 13 | `review` | `reviews` | Thành viên 2 |
| 14 | `notification` | `notifications` | Thành viên 3 |
| 15 | `audit` | `audit_logs` | Thành viên 1 |
| 16 | `idempotency` | `idempotency_keys` | Thành viên 2 |
| 17 | `chatbot` | *(không có bảng riêng)* | Thành viên 7 |

*Ghi chú*: So với tài liệu `docs/mo-ta-du-an.docx` v2 (31 bảng), base bổ sung 2 bảng `refresh_tokens` và `restaurant_info` (tổng 33 bảng) và ghi nhận chi tiết trong `docs/decisions.md`.

## 4. Kế hoạch chi tiết theo 9 Phase

### Phase 1: Khởi tạo repository & tài liệu kế hoạch
- Tạo cấu trúc thư mục gốc (`docs/`, `docs/adr/`, `docs/api/`, `backend/`, `frontend/`), `.gitignore`.
- Copy tài liệu nghiệp vụ vào `docs/mo-ta-du-an.docx`.
- Kiểm tra môi trường (Docker, Java 21, Node 22, npm, Git) và ghi vào `docs/progress.md`.
- Viết `docs/plan.md`, `git init`, tạo nhánh `main` và `develop`, commit Phase 1.

### Phase 2: Database MySQL 8.4 với Docker Desktop
- Tạo `docker-compose.yml` chuẩn MySQL 8.4 (cổng `3307:3306`, UTF-8 `utf8mb4`, UTC, healthcheck, volume bền vững).
- Tạo `.env.example` (không chứa mật khẩu thật) và `.env` cho máy dev (sinh mật khẩu chỉ gồm chữ và số, kiểm tra `.env` nằm trong `.gitignore`).
- Kiểm tra: `docker compose up -d`, trạng thái `healthy`, xác minh `SELECT VERSION(), @@character_set_server, @@collation_server, @@time_zone;`, kiểm tra bền vững dữ liệu bằng bảng tạm qua `down` / `up -d` rồi xóa bảng tạm.
- Cập nhật `docs/progress.md` và commit Phase 2.

### Phase 3: Backend Skeleton & ArchUnit
- Khởi tạo `backend/pom.xml`, Maven Wrapper (`mvnw`, `mvnw.cmd`, `.mvn/wrapper/`), `RestaurantHubApplication`.
- Tạo cấu hình `application.yml`, `application-dev.yml`, `application-test.yml` (fail-fast khi thiếu `JWT_SECRET`, `MYSQL_PASSWORD`, `DEV_SEED_PASSWORD`).
- Tạo package `common/` (`config`, `security`, `error`, `idempotency`, `websocket`, `time`, `web`, `persistence`, `ratelimit`, `util`).
- Tạo đủ 17 module trong `vn.restauranthub.modules.<module>` gồm `package-info.java` (mô tả trách nhiệm, bảng sở hữu, thành viên phụ trách) và khung thư mục `api`, `service`, `domain`, `repository`, `event`.
- Viết ArchUnit test kiểm tra ranh giới module, controller không trả entity, `common` không phụ thuộc module; kiểm chứng âm tính (tạo import chéo → test fail → hoàn tác).
- Chạy `./mvnw verify` pass, cập nhật `docs/progress.md` và commit Phase 3.

### Phase 4: Schema Database (Flyway V1–V9) & 33 JPA Entity
- Viết 9 file Flyway migration từ `V1__users_and_auth.sql` đến `V9__advanced_features.sql` đủ 33 bảng, khóa ngoại, index, ràng buộc `UNIQUE`, charset `utf8mb4_unicode_ci`, `DATETIME(3)` UTC, cột tiền `BIGINT`.
- Viết đủ 33 entity JPA đặt đúng `modules/<module>/domain/`, dùng `@Version` cho 7 bảng yêu cầu và `@Enumerated(EnumType.STRING)`.
- Chạy Testcontainers + chạy `spring-boot:run` với profile `dev` nối DB Docker để xác nhận `ddl-auto=validate` pass 100%.
- Cập nhật `docs/progress.md` và commit Phase 4.

### Phase 5: Bảo mật, Auth (Slice A), Xử lý lỗi, OpenAPI & Actuator
- Triển khai Spring Security stateless, JWT HS256 (15m), refresh token 256-bit ngẫu nhiên lưu SHA-256 trong `refresh_tokens`, cookie `httpOnly` + `SameSite=Strict` + path `/api/auth`, xoay vòng refresh token khi refresh, thu hồi khi logout.
- Triển khai `InMemoryRateLimiter` giới hạn 5 lần sai / 5 phút theo cặp `(username, IP)` cho `POST /api/auth/login`.
- Triển khai `@RestControllerAdvice` trả RFC 7807 `ProblemDetail` kèm `errorCode` (`ErrorCode` enum), `BusinessException`.
- Triển khai Slice A: `POST /api/auth/register`, `/login`, `/refresh`, `/logout`, `GET /api/auth/me`.
- Cấu hình springdoc-openapi (`/swagger-ui.html`, `/v3/api-docs`) và Actuator (`/actuator/health`, `/actuator/info`).
- Viết integration test đầy đủ cho Slice A + unit test `RateLimiter` và `ProblemDetail`.
- Chạy `./mvnw verify` pass, cập nhật `docs/progress.md` và commit Phase 5.

### Phase 6: Dữ liệu Seed Dev & Vertical Slice B, C
- Tạo `db/seed/dev/V1000__dev_reference_data.sql` (`restaurant_info`, 8 bàn `T01`–`T08`, 3 danh mục, 15 món, 6 nguyên liệu + recipes cho 5 món, 3 khu vực giao hàng).
- Tạo `DevDataSeeder` (`ApplicationRunner`, `@Profile("dev")`, `app.seed.enabled=true`) tạo 7 tài khoản vai trò (`admin`, `reception`, `chef`, `waiter`, `cashier`, `driver`, `customer`) với mật khẩu từ `DEV_SEED_PASSWORD` băm BCrypt, idempotent.
- Triển khai Slice B: `GET /api/menu-categories`, `GET /api/menu-items` (lọc theo `categoryId`, `minPrice`, `maxPrice`, `available`, tìm kiếm không phân biệt dấu `q`, phân trang & sắp xếp).
- Triển khai Slice C: `GET /api/restaurant-info` (công khai), `GET /api/restaurant-tables` (chỉ `ADMIN`, `RECEPTIONIST`).
- Viết integration test Testcontainers cho Slice B và Slice C.
- Chạy `./mvnw verify` pass, xuất `docs/api/openapi.json`, cập nhật `docs/progress.md` và commit Phase 6.

### Phase 7: Khung mở rộng (WebSocket, Feature Flags, 6 Interfaces)
- Cấu hình STOMP WebSocket `/ws`, broker `/topic`, `/queue`, prefix `/app`, interceptor xác thực JWT tại frame `CONNECT`, topic `/topic/kitchen`, và integration test kết nối thành công.
- Cấu hình `@ConfigurationProperties(prefix = "app.features")` đủ 17 cờ tính năng theo mục 5.6.
- Triển khai đủ 6 interface mở rộng và implementation mặc định kèm unit test riêng:
  1. `QrPaymentProvider` → `MockVietQrPaymentProvider`
  2. `EtaCalculator` → `HaversineEtaCalculator`
  3. `ProductSearchParser` → `KeywordProductSearchParser`
  4. `NotificationChannel` → `WebSocketNotificationChannel`
  5. `ReportExporter` → `CsvReportExporter`
  6. `RateLimiter` → `InMemoryRateLimiter`
- Chạy `./mvnw verify` pass, cập nhật `docs/progress.md` và commit Phase 7.

### Phase 8: Frontend (Vite + React + TypeScript)
- Khởi tạo ứng dụng React + Vite + TypeScript trong `frontend/`, cấu hình Tailwind CSS, React Router, TanStack Query, Axios, React Hook Form + Zod, Leaflet + `react-leaflet`, `@stomp/stompjs`, ESLint, Prettier, Vitest + RTL.
- Cấu trúc `src/` gồm `app/`, `api/`, `auth/`, `features/<module>/`, `shared/` (gồm `MapView`, `formatVND`, `formatDateVN`), `realtime/`.
- Vite proxy `/api` và `/ws` sang `http://localhost:8080`, giữ access token trong memory state của `AuthProvider`, refresh token qua cookie `httpOnly` với interceptor tự refresh đúng 1 lần khi 401.
- Xây dựng đầy đủ route công khai, khách hàng và 6 nhóm vai trò kèm layout/placeholder.
- Triển khai vertical slice: `/menu` (lọc danh mục, tìm kiếm, phân trang từ `/api/menu-items`), `/login` (đăng nhập thật), `/reception/tables` (tải danh sách bàn từ `/api/restaurant-tables`).
- Viết smoke test `App` và unit test luồng refresh 401 của `AuthProvider`.
- Chạy `npm run lint`, `npm run test`, `npm run build` đều pass, cập nhật `docs/progress.md` và commit Phase 8.

### Phase 9: Hoàn thiện tài liệu & Kiểm thử nghiệm thu toàn diện
- Viết đầy đủ tài liệu tiếng Việt: `README.md`, `docs/architecture.md` (kèm sơ đồ Mermaid), `docs/database.md`, `docs/ownership.md`, `docs/module-checklist.md`, `docs/decisions.md`, 5 file ADR trong `docs/adr/0001..0005`.
- Cập nhật `docs/api/openapi.json` từ `/v3/api-docs`.
- Chạy lại toàn bộ kiểm thử: `./mvnw verify`, `npm run lint`, `npm run test`, `npm run build`.
- Kiểm thử thủ công end-to-end: khởi động backend profile `dev`, kiểm tra `/actuator/health`, `/api/auth/login`, `/api/menu-items`, `/swagger-ui.html`, frontend `/menu`.
- Kiểm tra độ bền dữ liệu: `docker compose down` → `up -d` (dữ liệu seed vẫn còn), `docker compose down -v` → `up -d` (Flyway chạy lại sạch từ V1–V9 và V1000).
- Cập nhật `docs/progress.md`, commit Phase 9, merge `develop` về `main`.
