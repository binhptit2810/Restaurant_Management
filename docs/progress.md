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
