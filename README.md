# RestaurantHub — Base Project Hệ thống Quản lý Nhà hàng

Dự án nền tảng (base project) cho **RestaurantHub** — hệ thống quản lý nhà hàng phục vụ **3 hình thức** (**ăn tại bàn**, **đặt món đến lấy**, **đặt món giao tận nơi**) và **7 vai trò** (`ADMIN`, `RECEPTIONIST`, `CHEF`, `WAITER`, `CASHIER`, `DELIVERY_DRIVER`, `CUSTOMER`).

Kiến trúc **Modular Monolith** gồm **17 module**, **33 bảng MySQL**, kiểm soát ranh giới tự động bằng **ArchUnit** để nhóm **7 thành viên** phát triển song song mà không phải refactor lớn.

---

## 1. Công nghệ & Phiên bản đã chọn

### Database & Hạ tầng
- **Docker Desktop** (WSL2 trên Windows) + **Docker Compose**
- **MySQL**: `8.4` (`mysql:8.4`, host port `3307` → container `3306`, `utf8mb4_unicode_ci`, timezone `+00:00`)

### Backend (`backend/`)
- **Java**: `21` LTS (Maven Wrapper `3.3.4` → Apache Maven `3.9.16`, không cần cài Maven toàn cục)
- **Spring Boot**: `3.5.16` (Spring Web, Spring Data JPA, Spring Security, Spring Validation, Actuator, WebSocket STOMP)
- **Flyway**: `flyway-core` + `flyway-mysql` (quản lý bởi Spring Boot BOM)
- **MySQL Connector/J**: runtime (quản lý bởi Spring Boot BOM)
- **OpenAPI / Swagger UI**: `springdoc-openapi-starter-webmvc-ui` `2.10.1`
- **JWT**: JJWT `0.13.0` (`jjwt-api`, `jjwt-impl`, `jjwt-jackson`)
- **Testing**: JUnit 5, Spring Boot Test, Spring Security Test, Testcontainers `1.21.4` (`mysql`, `junit-jupiter`), ArchUnit `1.5.1`
- *(Không dùng Lombok, không dùng MapStruct; DTO viết bằng Java `record`)*

### Frontend (`frontend/`)
- **Node.js**: `22` LTS
- **Vite**: `6.4` · **React**: `19.1` · **TypeScript**: `5.8`
- **Routing & Data**: React Router `7.6`, TanStack Query `5.76`, Axios `1.9`
- **Form & Validation**: React Hook Form `7.56`, `@hookform/resolvers` `5.0`, Zod `3.25`
- **Styling**: Tailwind CSS `4.1` (`@tailwindcss/vite`)
- **Bản đồ & Realtime**: Leaflet `1.9` + `react-leaflet` `5.0` (OpenStreetMap), `@stomp/stompjs` `7.1`
- **Chất lượng & Test**: ESLint `9`, Prettier `3.5`, Vitest `3.2`, React Testing Library `16.3`

---

## 2. Yêu cầu môi trường & Cổng sử dụng

| Công cụ | Phiên bản tối thiểu | Ghi chú |
| --- | --- | --- |
| Docker Desktop | Mới nhất | Trên Windows cần bật backend **WSL2** và mở Docker Desktop trước khi chạy |
| JDK | Java 21 LTS | Thiết lập `JAVA_HOME` trỏ về JDK 21 |
| Node.js / npm | Node 22 LTS | Kiểm tra `node -v` và `npm -v` |
| Git | 2.x | Kiểm tra `git --version` |

Cổng mặc định:
- **MySQL (host)**: `3307` *(container chạy `3306`, tránh đụng MySQL cài sẵn)*
- **Backend API**: `8080`
- **Frontend (Vite dev)**: `5173` *(proxy `/api` và `/ws` sang `http://localhost:8080`)*

---

## 3. Hướng dẫn chạy nhanh trong 3 bước

### Bước 1: Bật Docker Desktop và cấu hình `.env`

1. Mở **Docker Desktop** và đợi trạng thái **Engine running** (xác nhận bằng `docker info`).
2. Tạo file `.env` từ mẫu `.env.example` và điền mật khẩu **chỉ gồm chữ và số** (`JWT_SECRET` tối thiểu 32 ký tự):

**Windows (PowerShell):**
```powershell
Copy-Item .env.example .env
# Mở .env và điền MYSQL_ROOT_PASSWORD, MYSQL_PASSWORD, JWT_SECRET (>=32 ký tự), DEV_SEED_PASSWORD
```

**macOS / Linux (bash):**
```bash
cp .env.example .env
# Mở .env và điền MYSQL_ROOT_PASSWORD, MYSQL_PASSWORD, JWT_SECRET (>=32 ký tự), DEV_SEED_PASSWORD
```

### Bước 2: Khởi động MySQL 8.4 bằng Docker Compose

```bash
docker compose up -d
docker compose ps
```

Đợi cột `STATUS` của `restauranthub-mysql` hiện `healthy`.

### Bước 3: Chạy Backend và Frontend

**Windows (PowerShell) — Terminal 1 (Backend, profile `dev`):**
```powershell
# Nếu PATH mặc định chưa phải JDK 21, trỏ JAVA_HOME về JDK 21 của bạn:
# $env:JAVA_HOME = "C:\Users\Dell\.jdks\ms-21.0.12.1"
cd backend
.\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
```

**Windows (PowerShell) — Terminal 2 (Frontend):**
```powershell
cd frontend
npm install
npm run dev
```

**macOS / Linux (bash) — Terminal 1 (Backend, profile `dev`):**
```bash
cd backend
./mvnw spring-boot:run -Dspring-boot.run.profiles=dev
```

**macOS / Linux (bash) — Terminal 2 (Frontend):**
```bash
cd frontend
npm install
npm run dev
```

> Profile `dev` tự động nạp file `../.env` (vẫn từ chối khởi động nếu thiếu `JWT_SECRET`, `MYSQL_PASSWORD` hoặc `DEV_SEED_PASSWORD`). Khi đóng gói container sau này, các biến môi trường hệ thống tự động ghi đè mà không cần sửa code.

Sau khi khởi động thành công:
- Frontend: `http://localhost:5173` (thực đơn: `http://localhost:5173/menu`, đăng nhập: `http://localhost:5173/login`, sơ đồ bàn lễ tân: `http://localhost:5173/reception/tables`)
- Swagger UI: `http://localhost:8080/swagger-ui.html`
- Health check: `http://localhost:8080/actuator/health`

---

## 4. Tài khoản mẫu (profile `dev`) & Cổng đăng nhập theo từng vai trò

`DevDataSeeder` tự động tạo 7 tài khoản (kiểm tra tồn tại trước khi tạo để khởi động lại không trùng). Mật khẩu chung lấy từ biến `DEV_SEED_PASSWORD` trong file `.env`.

- **Mỗi vai trò có trang đăng nhập riêng** (backend xác thực `expectedRole` ở `POST /api/auth/login`, sai cổng vai trò trả `403 ACCESS_DENIED`).
- **Chỉ khách hàng (`CUSTOMER`) mới có đăng ký tài khoản** tại `/register` (`POST /api/auth/register`).
- **Quản trị viên (`ADMIN`)** tạo tài khoản cho 6 vai trò nhân viên tại `/admin/users` (`POST /api/admin/users`, `GET /api/admin/users`).

| Username | Vai trò (`ROLE_*`) | Cổng đăng nhập riêng | Trang làm việc mặc định | Tự đăng ký |
| --- | --- | --- | --- | --- |
| `customer` | `CUSTOMER` | `/login` | `/menu` và `/account/orders` | Có (`/register`) |
| `admin` | `ADMIN` | `/admin/login` | `/admin/users` | Không (ADMIN cấp) |
| `reception` | `RECEPTIONIST` | `/reception/login` | `/reception/tables` | Không (ADMIN cấp) |
| `chef` | `CHEF` | `/kitchen/login` | `/kitchen` | Không (ADMIN cấp) |
| `waiter` | `WAITER` | `/waiter/login` | `/waiter` | Không (ADMIN cấp) |
| `cashier` | `CASHIER` | `/cashier/login` | `/cashier` | Không (ADMIN cấp) |
| `driver` | `DELIVERY_DRIVER` | `/driver/login` | `/driver` | Không (ADMIN cấp) |

---

## 5. Reset Database & Làm mới Tài liệu OpenAPI

### Reset toàn bộ dữ liệu MySQL (xóa volume)
```bash
docker compose down -v
docker compose up -d
```
Khi chạy lại backend profile `dev`, Flyway sẽ tự động áp dụng sạch từ `V1`–`V9` và `V1000__dev_reference_data.sql`, sau đó `DevDataSeeder` tạo lại 7 tài khoản.

### Làm mới `docs/api/openapi.json`
Khi backend đang chạy ở cổng `8080`:

**PowerShell:**
```powershell
Invoke-WebRequest -Uri http://localhost:8080/v3/api-docs -OutFile docs/api/openapi.json
```

**bash:**
```bash
curl -s http://localhost:8080/v3/api-docs -o docs/api/openapi.json
```

---

## 6. Lệnh chạy kiểm thử

### Backend (Unit + ArchUnit + Integration Testcontainers MySQL 8.4)
**PowerShell:**
```powershell
cd backend
.\mvnw.cmd verify
```

**bash:**
```bash
cd backend
./mvnw verify
```

### Frontend (ESLint + Vitest/RTL + TypeScript & Vite Build)
```bash
cd frontend
npm run lint
npm run test
npm run build
```

### Kiểm tra thủ công (đã xác minh)
```bash
docker compose up -d
cd backend && ./mvnw spring-boot:run -Dspring-boot.run.profiles=dev   # Windows: .\mvnw.cmd spring-boot:run "-Dspring-boot.run.profiles=dev"
curl -i http://localhost:8080/actuator/health
# -> HTTP/1.1 200 OK {"status":"UP"}

curl -i -X POST http://localhost:8080/api/auth/login -H "Content-Type: application/json" -d '{"username":"admin","password":"<DEV_SEED_PASSWORD>"}'
# -> HTTP/1.1 200 OK (accessToken trong body + Set-Cookie: refresh_token=...; Path=/api/auth; HttpOnly; SameSite=Strict)

curl -i "http://localhost:8080/api/menu-items?page=0&size=5"
# -> HTTP/1.1 200 OK (5/15 món ăn seed, totalElements=15, totalPages=3)

cd frontend && npm run dev
# -> Mở http://localhost:5173/menu hiển thị thực đơn qua Vite proxy; Swagger UI tại http://localhost:8080/swagger-ui.html
```

---

## 7. Xử lý lỗi thường gặp

1. **Docker Desktop chưa chạy** (`failed to connect to the docker API at npipe:////./pipe/dockerDesktopLinuxEngine`):
   - Mở Docker Desktop và chờ biểu tượng ở khay hệ thống báo **Engine running**. Kiểm tra lại bằng `docker info`.
2. **WSL2 chưa bật (Windows)**:
   - Mở PowerShell (Administrator) chạy `wsl --install` hoặc `wsl --set-default-version 2`, khởi động lại máy, rồi mở Docker Desktop → Settings → General → bật *Use the WSL 2 based engine*.
3. **Cổng `3307` đang bị chiếm** (`bind: Only one usage of each socket address`):
   - Kiểm tra tiến trình chiếm cổng (PowerShell): `Get-NetTCPConnection -LocalPort 3307 | Select-Object OwningProcess` và `Get-Process -Id <PID>`.
   - Nếu do XAMPP MySQL dịch vụ `mysql` chiếm `3307`, dừng bằng PowerShell (Administrator): `Stop-Service -Name mysql` (hoặc bấm **Stop** trong XAMPP Control Panel).
4. **Testcontainers không tìm thấy Docker**:
   - Đảm bảo Docker Desktop đang chạy và lệnh `docker ps` hoạt động bình thường. Nếu từng thay đổi Docker context, đặt lại về `docker context use desktop-linux` (Windows) hoặc `default` (macOS).
5. **Maven báo sai phiên bản Java**:
   - Đảm bảo `JAVA_HOME` trỏ tới **JDK 21** (ví dụ `$env:JAVA_HOME = "C:\Users\Dell\.jdks\ms-21.0.12.1"`).

---

## 8. Tài liệu dự án & Hướng dẫn thêm tính năng

- Kế hoạch triển khai: [docs/plan.md](docs/plan.md)
- Mô tả dự án chi tiết, kế hoạch 4 tuần (09/12/2026 – 05/01/2027) & nhánh Git 7 thành viên: [docs/mo-ta-du-an-chi-tiet.md](docs/mo-ta-du-an-chi-tiet.md)
- Nhật ký tiến độ từng phase: [docs/progress.md](docs/progress.md)
- Kiến trúc hệ thống & Mermaid: [docs/architecture.md](docs/architecture.md)
- Thiết kế 33 bảng cơ sở dữ liệu: [docs/database.md](docs/database.md)
- Phân công 17 module cho 7 thành viên: [docs/ownership.md](docs/ownership.md)
- **Hướng dẫn từng bước thêm tính năng / module mới**: [docs/module-checklist.md](docs/module-checklist.md)
- Quyết định kỹ thuật & điểm bổ sung: [docs/decisions.md](docs/decisions.md)
- Các bản ghi quyết định kiến trúc (ADR): [docs/adr/](docs/adr/)
- Tài liệu OpenAPI JSON: [docs/api/openapi.json](docs/api/openapi.json)
- Tài liệu mô tả nghiệp vụ v2: [docs/mo-ta-du-an.docx](docs/mo-ta-du-an.docx)
