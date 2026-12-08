# Nhật ký tiến độ thực hiện — RestaurantHub

## Kiểm tra môi trường tiên quyết (Mục 2)

Thời điểm kiểm tra: 2026-12-08 (Windows, PowerShell 5.1)

| Công cụ / Điều kiện | Lệnh kiểm tra | Kết quả thực tế | Trạng thái |
| --- | --- | --- | --- |
| Docker CLI | `docker version` | Client `29.10.1` (API `1.57`, context `desktop-linux`) | Đạt (Client) |
| Docker Compose | `docker compose version` | `v5.8.1` | Đạt |
| Docker Daemon (Desktop) | `docker info` | ServerVersion `29.10.1`, OS `Docker Desktop` (WSL2, Linux x86_64, 16 CPUs) | Đạt (đã mở) |
| WSL2 | `wsl --status` | Default Distribution: `docker-desktop`, Default Version: `2` | Đạt |
| Java (PATH mặc định) | `java -version` | `23.0.2` (Oracle JDK 23) | Cần dùng JDK 21 |
| Java 21 (có sẵn trên máy) | `C:\Users\Dell\.jdks\ms-21.0.12.1\bin\java.exe -version` | `openjdk version "21.0.12.1" 2026-08-18 LTS` (Microsoft Build of OpenJDK) | Đạt (dùng qua `JAVA_HOME`) |
| Node.js | `node -v` | `v22.18.0` | Đạt |
| npm | `npm -v` | `10.9.3` | Đạt |
| Git | `git --version` | `git version 2.47.1.windows.2` | Đạt |
| Cổng 3307, 8080, 5173 | `Get-NetTCPConnection -LocalPort 3307,8080,5173` | Đã dừng dịch vụ XAMPP `mysql` trên 3307; cổng 3307, 8080, 5173 sẵn sàng | Đạt |

### Ghi chú môi trường đã xử lý

1. **Docker Desktop & cổng `3307`**: Đã khởi động Docker Desktop (Engine `29.10.1`, WSL2) và dừng dịch vụ XAMPP `mysql` trước đó chiếm cổng `3307`. Container `restauranthub-mysql` hoạt động bình thường trên cổng `3307`.
2. **Lưu ý về JDK 21**:
   - Lệnh `java` mặc định trong `PATH` đang trỏ tới JDK `23.0.2`, trong khi máy đã cài sẵn **Microsoft OpenJDK 21.0.12.1 LTS** tại `C:\Users\Dell\.jdks\ms-21.0.12.1`.
   - Khi chạy Maven Wrapper ở các phase sau, thiết lập `JAVA_HOME=C:\Users\Dell\.jdks\ms-21.0.12.1` để đảm bảo biên dịch và chạy đúng trên JDK 21.

---

## Phase 1: Khởi tạo repository & tài liệu kế hoạch

- **Trạng thái**: Hoàn thành (`10cf76e`)
- **Công việc đã làm**:
  - Khởi tạo cấu trúc thư mục gốc: `docs/`, `docs/adr/`, `docs/api/`, `backend/`, `frontend/`.
  - Tạo `.gitignore` theo đúng quy định mục 11 (`.env`, `target/`, `node_modules/`, `dist/`, `.idea/`, `*.iml`, `.DS_Store`, ...).
  - Copy tài liệu nghiệp vụ `RestaurantHub_Mo_ta_du_an_v2.docx` vào `docs/mo-ta-du-an.docx` và đọc toàn bộ nội dung trước khi lập kế hoạch.
  - Viết `docs/plan.md` chi tiết cho 9 phase, 17 module, 33 bảng.
  - Tạo `docs/progress.md` ghi nhận kết quả kiểm tra môi trường.
  - Khởi tạo Git repository với nhánh `main` và `develop`.
- **Kiểm tra Phase 1**: Xác nhận đủ thư mục, tài liệu và commit sạch trên `main`, tách nhánh `develop`.

---

## Phase 2: Database MySQL 8.4 với Docker Desktop

- **Trạng thái**: Hoàn thành
- **Công việc đã làm**:
  - Tạo `docker-compose.yml` cấu hình `mysql:8.4` (`restauranthub-mysql`, cổng `3307:3306`, `utf8mb4`, `utf8mb4_unicode_ci`, `+00:00`, volume `restauranthub_mysql_data`, healthcheck `mysqladmin ping`).
  - Tạo `.env.example` (không chứa mật khẩu thật) và `.env` cho máy dev với mật khẩu chữ-số ngẫu nhiên (đã xác nhận bị ignore bởi `.gitignore`).
- **Kiểm tra Phase 2 (Mục 4.4)**:
  - `docker compose up -d --wait` → `restauranthub-mysql` đạt trạng thái `healthy` trên `0.0.0.0:3307->3306/tcp`.
  - `SELECT VERSION(), @@character_set_server, @@collation_server, @@time_zone;` → `8.4.13`, `utf8mb4`, `utf8mb4_unicode_ci`, `+00:00`.
  - Tạo bảng tạm `phase2_persistence_check` → `docker compose down` → `docker compose up -d --wait` → dữ liệu `(1, 'persisted-ok')` vẫn còn nguyên vẹn → xóa bảng tạm.
  - `git check-ignore -v .env` → `.gitignore:2:.env`.

---

## Phase 3: Backend Skeleton & ArchUnit

- **Trạng thái**: Hoàn thành
- **Công việc đã làm**:
  - Tạo `backend/pom.xml` với Spring Boot `3.5.16`, Java `21`, Flyway (`flyway-core` + `flyway-mysql`), MySQL Connector/J, WebSocket STOMP, `springdoc-openapi-starter-webmvc-ui` `2.10.1`, JJWT `0.13.0`, Testcontainers `1.21.4` (`mysql`, `junit-jupiter`), ArchUnit `1.5.1` (không dùng Lombok, không dùng MapStruct).
  - Cài đặt Maven Wrapper chính thức `3.3.4` (`mvnw`, `mvnw.cmd`, `.mvn/wrapper/maven-wrapper.properties`, Apache Maven `3.9.16`).
  - Tạo cấu hình `application.yml`, `application-dev.yml`, `application-test.yml` (không đặt mặc định cho `JWT_SECRET`, `MYSQL_PASSWORD`, `DEV_SEED_PASSWORD`).
  - Tạo package `common/` (`config`, `error`, `idempotency`, `persistence`, `ratelimit`, `security`, `time`, `util`, `web`, `websocket`).
  - Tạo đủ 17 module trong `vn.restauranthub.modules.*`, mỗi module có `package-info.java` ghi rõ trách nhiệm, bảng sở hữu, thành viên phụ trách và 5 package con (`api`, `service`, `domain`, `repository`, `event`).
  - Tạo `AbstractIntegrationTest` (`TestcontainersConfiguration` dùng `@ServiceConnection` với `mysql:8.4`), `ContextLoadsTest`, `ArchitectureTest`.
- **Kiểm tra Phase 3**:
  - `mvnw.cmd verify` (trên JDK `21.0.12.1`): **7/7 tests passed** (`ArchitectureTest`: 6, `ContextLoadsTest`: 1 trên MySQL `8.4.13`, `utf8mb4_unicode_ci`, `+00:00`).
  - Kiểm chứng âm tính ArchUnit (Mục 14): tạo tạm `TempOrderViolation` (`modules.order.service`) import `TempMenuInternal` (`modules.menu.domain`) → `mvnw.cmd test -Dtest=ArchitectureTest` **FAIL (exit code 1)** đúng quy tắc ngăn truy cập chéo module → xóa 2 file tạm → chạy lại **6/6 PASS (exit code 0)**.

---

## Phase 4: Schema Database (Flyway V1–V9) & 33 JPA Entity

- **Trạng thái**: Hoàn thành
- **Công việc đã làm**:
  - Viết 9 file Flyway migration từ `V1__users_and_auth.sql` đến `V9__advanced_features.sql` tạo đủ **33 bảng** (gồm 2 bảng bổ sung `refresh_tokens`, `restaurant_info` so với tài liệu v2), đầy đủ khóa ngoại (`ON DELETE RESTRICT`, riêng `refresh_tokens.user_id` dùng `ON DELETE CASCADE`), các index & ràng buộc `UNIQUE` tối thiểu theo mục 6.2, charset `utf8mb4_unicode_ci`, `DATETIME(3)` UTC, cột tiền `BIGINT`, trạng thái `VARCHAR(30)`, cột `version` cho 7 bảng optimistic locking, cột `active`/`deleted_at` cho 3 bảng soft-delete, và seed sẵn 7 vai trò trong `roles`.
  - Tạo đủ **33 entity JPA** và các enum trạng thái đặt đúng `modules/<module>/domain/`, dùng scalar ID cho khóa ngoại liên module nhằm tuân thủ quy tắc ArchUnit.
- **Kiểm tra Phase 4**:
  - `mvnw.cmd verify`: **7/7 tests passed** (`ArchitectureTest`: 6, `ContextLoadsTest`: xác nhận 33 bảng, 7 vai trò, 33 JPA entity và `ddl-auto=validate` pass trên Testcontainers MySQL `8.4.13`).
  - Khởi động Spring Boot profile `dev` nối trực tiếp Docker MySQL (`localhost:3307`): `/actuator/health` trả `{"status":"UP"}`, `flyway_schema_history` áp dụng thành công V1–V9 (`success = 1`), `domain_tables = 33`, `ddl-auto=validate` pass.

---

## Phase 5: Bảo mật, Auth (Slice A), Rate Limit, ProblemDetail, OpenAPI & Actuator

- **Trạng thái**: Hoàn thành
- **Công việc đã làm**:
  - Triển khai Spring Security stateless với `JwtTokenService` (JJWT `0.13.0` HS256, claim `sub`, `uid`, `roles`, `exp`, TTL 15 phút), `JwtAuthenticationFilter`, `@EnableMethodSecurity`, danh sách endpoint công khai theo mục 5.7, và custom `AuthenticationEntryPoint`/`AccessDeniedHandler` trả RFC 7807 `ProblemDetail`.
  - Triển khai `GlobalExceptionHandler` trả RFC 7807 `ProblemDetail` kèm `errorCode` (`ErrorCode` enum) và `timestamp` UTC, không lộ stack trace.
  - Triển khai `InMemoryRateLimiter` giới hạn 5 lần đăng nhập sai trong 5 phút theo cặp `(username, IP)` trả 429 `RATE_LIMITED`.
  - Triển khai facade công khai `UserAccountFacade` ở `modules.user.api` (tách ranh giới module chuẩn ArchUnit) và `UserAccountService`.
  - Triển khai Slice A (`AuthController`, `AuthService`, `RefreshTokenRepository`): `POST /api/auth/register`, `POST /api/auth/login`, `POST /api/auth/refresh` (xoay vòng refresh token 256-bit lưu SHA-256 trong `refresh_tokens`, cookie `HttpOnly; SameSite=Strict; Path=/api/auth`), `POST /api/auth/logout`, `GET /api/auth/me`.
  - Cấu hình `OpenApiConfig` (Bearer JWT scheme, Swagger UI tại `/swagger-ui.html`, `/v3/api-docs`).
- **Kiểm tra Phase 5**:
  - `mvnw.cmd verify`: **14/14 tests passed** (`ArchitectureTest`: 6, `GlobalExceptionHandlerTest`: 2, `InMemoryRateLimiterTest`: 2, `ContextLoadsTest`: 1, `AuthSliceIntegrationTest`: 3).

---

## Phase 6: Slice B, Slice C & Dữ liệu Seed Dev

- **Trạng thái**: Hoàn thành
- **Công việc đã làm**:
  - Tạo `db/seed/dev/V1000__dev_reference_data.sql`: 1 dòng `restaurant_info`, 8 bàn `T01`–`T08`, 3 nhóm món (`Gà`, `Cơm`, `Đồ uống`), 15 món ăn giá VND, 6 nguyên liệu, công thức cho 5 món và 3 khu vực giao hàng.
  - Tạo `DevDataSeeder` (`ApplicationRunner`, `@Profile("dev")`, `@ConditionalOnProperty(app.seed.enabled=true)`) tạo idempotent 7 tài khoản theo 7 vai trò (`admin`, `reception`, `chef`, `waiter`, `cashier`, `driver`, `customer`) dùng mật khẩu `DEV_SEED_PASSWORD` băm BCrypt.
  - Triển khai Slice B (`MenuController`, `MenuQueryService`, `MenuCategoryRepository`, `MenuItemRepository`): `GET /api/menu-categories`, `GET /api/menu-items` (lọc `categoryId`, `minPrice`, `maxPrice`, `available`, tìm kiếm tiếng Việt không phân biệt dấu `q`, phân trang `PageResponse`, sắp xếp có whitelist).
  - Triển khai Slice C: `GET /api/restaurant-info` (công khai) và `GET /api/restaurant-tables` (`@PreAuthorize("hasAnyRole('ADMIN', 'RECEPTIONIST')")`).
  - Xuất tài liệu API từ `/v3/api-docs` ra `docs/api/openapi.json`.
- **Kiểm tra Phase 6**:
  - `mvnw.cmd verify`: **17/17 tests passed** (bổ sung `MenuSliceIntegrationTest`: 1, `RestaurantAndTableSliceIntegrationTest`: 2 — xác nhận `q=ga` khớp `"Gà..."`, lọc giá/danh mục/phân trang, `CUSTOMER` gọi `/api/restaurant-tables` trả 403 `ACCESS_DENIED`).
  - Chạy live profile `dev` nối Docker MySQL: `V1000` & `DevDataSeeder` chạy sạch, đăng nhập `admin` thành công, `/api/restaurant-tables` trả 8 bàn (`T01`–`T08`), `/api/menu-items?page=0&size=5` trả 5/15 món, `/api/restaurant-info` trả `RestaurantHub Kitchen & Grill`, xuất `docs/api/openapi.json` (6848 bytes).

---

## Phase 7: Khung mở rộng (WebSocket STOMP, Feature Flags & 6 Interfaces)

- **Trạng thái**: Hoàn thành
- **Công việc đã làm**:
  - Cấu hình STOMP WebSocket (`WebSocketConfig`, `StompJwtChannelInterceptor`, `WebSocketTopics`): endpoint `/ws`, broker `/topic` & `/queue`, prefix `/app`, xác thực JWT ở frame `CONNECT`, topic `/topic/kitchen`.
  - Xác nhận bind toàn bộ 17 cờ tính năng (`FeatureFlagsProperties`) với mặc định an toàn (`jwt-rate-limit: true`, 16 cờ nâng cao `false`).
  - Triển khai đủ 6 interface mở rộng cùng implementation mặc định và unit test riêng theo mục 5.5:
    1. `payment.provider.QrPaymentProvider` → `MockVietQrPaymentProvider`
    2. `delivery.eta.EtaCalculator` → `HaversineEtaCalculator`
    3. `chatbot.intent.ProductSearchParser` → `KeywordProductSearchParser`
    4. `notification.channel.NotificationChannel` → `WebSocketNotificationChannel`
    5. `report.export.ReportExporter` → `CsvReportExporter`
    6. `common.ratelimit.RateLimiter` → `InMemoryRateLimiter`
- **Kiểm tra Phase 7**:
  - `mvnw.cmd verify`: **27/27 tests passed** (0 failures, 0 errors, 0 skipped), gồm `WebSocketStompIntegrationTest` kết nối thành công `/ws` với Bearer JWT và nhận tin nhắn trên `/topic/kitchen`, `FeatureFlagsPropertiesTest`, và unit test cho đủ 6 điểm mở rộng.

---

## Phase 8: Frontend (Vite + React 19 + TypeScript + Tailwind CSS v4)

- **Trạng thái**: Hoàn thành
- **Công việc đã làm**:
  - Khởi tạo ứng dụng React `19.1` + Vite `6.4` + TypeScript `5.8` + Tailwind CSS `4.1` (`@tailwindcss/vite`) + React Router `7.6` + TanStack Query `5.76` + Axios `1.9` + React Hook Form `7.56` + Zod `3.25` + Leaflet `1.9` & `react-leaflet` `5.0` + `@stomp/stompjs` `7.1` + ESLint `9` + Prettier `3.5` + Vitest `3.2` + React Testing Library `16.3`.
  - Tổ chức đủ cấu trúc `src/` gồm `app/`, `api/`, `auth/`, `features/<module>/`, `shared/` (gồm `MapView` bọc Leaflet, `formatVND`, `formatDateVN` chuyển UTC sang `Asia/Ho_Chi_Minh`), `realtime/` (`RealtimeStompClient`).
  - Cấu hình Vite dev proxy `/api` và `/ws` sang `http://localhost:8080`, giữ access token trong state bộ nhớ của `AuthProvider` (không lưu `localStorage`), interceptor Axios tự gọi `/api/auth/refresh` đúng 1 lần khi 401 rồi thử lại hoặc đăng xuất khi thất bại.
  - Khai báo đầy đủ route công khai (`/`, `/menu`, `/login`, `/register`), khách hàng (`/account/orders`, `/orders/:id/track`) và 6 nhóm vai trò (`/admin/*`, `/reception/*`, `/kitchen/*`, `/waiter/*`, `/cashier/*`, `/driver/*`) với layout riêng.
  - Triển khai vertical slice thực tế: trang `/` hiển thị `/api/restaurant-info` + bản đồ `MapView`, trang `/menu` lọc danh mục/tìm kiếm không dấu/sắp xếp/phân trang từ `/api/menu-items`, trang `/login` và `/register` gọi API thật, trang `/reception/tables` hiển thị bàn từ `/api/restaurant-tables`.
- **Kiểm tra Phase 8**:
  - `npm run lint`: PASS (0 errors, 0 warnings).
  - `npm run test`: PASS (**5/5 tests**, 3 suites: `App.test.tsx`, `AuthProvider.test.tsx`, `format.test.ts`).
  - `npm run build` (`tsc -b && vite build`): PASS (built in 5.00s).

---

## Phase 9: Hoàn thiện Tài liệu & Kiểm thử Nghiệm thu Toàn diện

- **Trạng thái**: Hoàn thành
- **Công việc đã làm**:
  - Viết hoàn chỉnh `README.md` tiếng Việt (yêu cầu môi trường, phiên bản stack, hướng dẫn 3 bước cho PowerShell và bash, tài khoản dev, reset DB, làm mới OpenAPI, xử lý lỗi thường gặp, liên kết checklist).
  - Viết toàn bộ tài liệu trong `docs/`: `architecture.md` (kèm sơ đồ Mermaid kiến trúc, luồng request & WebSocket), `database.md` (33 bảng), `ownership.md` (17 module × 7 thành viên), `module-checklist.md` (9 bước), `decisions.md`, và 5 file ADR (`0001`–`0005`).
  - Làm mới `docs/api/openapi.json` (6848 bytes) từ `/v3/api-docs`.
- **Kiểm tra nghiệm thu Phase 9**:
  - **Bền vững dữ liệu (`docker compose down` → `up -d`)**: container `restauranthub-mysql` healthy; dữ liệu seed vẫn còn nguyên (`menu_items = 15`, `restaurant_tables = 8`, `users = 7`, `flyway_schema_history = 10`).
  - **Reset sạch volume (`docker compose down -v` → `up -d`)**: khởi động backend profile `dev` → Flyway tự áp dụng sạch từ đầu `V1`–`V9` và `V1000` (`success = 1`), `DevDataSeeder` tạo lại đủ 7 tài khoản, `ddl-auto=validate` pass, `/actuator/health` = `{"status":"UP"}`.
  - **Kiểm tra live E2E**:
    - `/swagger-ui.html`: HTTP `200`, `/v3/api-docs`: HTTP `200`.
    - Login → Refresh (cookie `HttpOnly`) → Logout (`204`) thành công cho `admin`, `reception`, `customer`.
    - Frontend Vite dev (`:5173`): `GET http://localhost:5173/menu` → `200`, `GET http://localhost:5173/api/menu-items?page=0&size=5` qua proxy → `totalElements = 15`, `content = 5`.
  - **Bộ test tự động cuối cùng**:
    - Backend `mvnw.cmd verify`: **27/27 tests passed** (0 failures, 0 errors, 0 skipped).
    - Frontend `npm run lint`: **PASS** (0 errors, 0 warnings); `npm run test`: **5/5 tests passed**; `npm run build`: **PASS**.

---

## Cập nhật sau Phase 9: Tách cổng đăng nhập cho 7 vai trò & ADMIN tạo tài khoản nhân viên

- **Trạng thái**: Hoàn thành
- **Công việc đã làm**:
  - **Backend**:
    - Bổ sung trường tùy chọn `expectedRole` vào `LoginRequest` và kiểm tra trong `AuthService`: sai vai trò cổng đăng nhập trả `403 ACCESS_DENIED` (không cấp access token hay refresh cookie).
    - Giữ `POST /api/auth/register` chỉ cấp vai trò `CUSTOMER`.
    - Thêm `AdminUserController` (`GET /api/admin/users`, `POST /api/admin/users`, `@PreAuthorize("hasRole('ADMIN')")`) và `UserAdminService` cho phép `ADMIN` xem danh sách tài khoản và tạo tài khoản cho 6 vai trò nhân viên (`RECEPTIONIST`, `CHEF`, `WAITER`, `CASHIER`, `DELIVERY_DRIVER`, `ADMIN`; từ chối `CUSTOMER` với `422 BUSINESS_RULE_VIOLATED`).
  - **Frontend**:
    - Tách 7 trang đăng nhập riêng: `/login` (`CUSTOMER` — duy nhất có liên kết `/register`), `/admin/login`, `/reception/login`, `/kitchen/login`, `/waiter/login`, `/cashier/login`, `/driver/login` (không có đăng ký, hiển thị thông báo tài khoản do ADMIN cấp).
    - Cập nhật `RequireRole` điều hướng người chưa đăng nhập về đúng trang login của từng vai trò, và `RoleWorkspaceLayout` đăng xuất về đúng cổng vai trò tương ứng.
    - Triển khai trang quản trị thực tế `/admin/users` (`AdminUsersPage`) để `ADMIN` tạo tài khoản 6 vai trò nhân viên và xem danh sách tài khoản hệ thống.
  - Cập nhật `docs/api/openapi.json`, `README.md`, `docs/decisions.md`.
- **Kiểm tra**:
  - Backend `mvnw.cmd verify`: **29/29 tests passed** (bổ sung kiểm thử `expectedRole` trong `AuthSliceIntegrationTest` và `AdminUserManagementIntegrationTest`, ArchUnit 6/6 pass).
  - Frontend: `npm run lint` PASS (0 errors/warnings), `npm run test` **7/7 tests passed** (4 suites), `npm run build` PASS.
