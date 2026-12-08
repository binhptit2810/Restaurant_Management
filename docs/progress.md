# Nhật ký tiến độ thực hiện — RestaurantHub

## Kiểm tra môi trường tiên quyết (Mục 2)

Thời điểm kiểm tra: 2026-12-08 (Windows, PowerShell 5.1)

| Công cụ / Điều kiện | Lệnh kiểm tra | Kết quả thực tế | Trạng thái |
| --- | --- | --- | --- |
| Docker CLI | `docker version` | Client `29.10.1` (API `1.57`, context `desktop-linux`) | Đạt (Client) |
| Docker Compose | `docker compose version` | `v5.8.1` | Đạt |
| Docker Daemon (Desktop) | `docker info` | **LỖI**: `failed to connect to the docker API at npipe:////./pipe/dockerDesktopLinuxEngine` | **CHẶN (Docker Desktop chưa chạy)** |
| WSL2 | `wsl --status` | Default Distribution: `docker-desktop`, Default Version: `2` | Đạt |
| Java (PATH mặc định) | `java -version` | `23.0.2` (Oracle JDK 23) | Cần dùng JDK 21 |
| Java 21 (có sẵn trên máy) | `C:\Users\Dell\.jdks\ms-21.0.12.1\bin\java.exe -version` | `openjdk version "21.0.12.1" 2026-08-18 LTS` (Microsoft Build of OpenJDK) | Đạt (dùng qua `JAVA_HOME`) |
| Node.js | `node -v` | `v22.18.0` | Đạt |
| npm | `npm -v` | `10.9.3` | Đạt |
| Git | `git --version` | `git version 2.47.1.windows.2` | Đạt |
| Cổng 3307, 8080, 5173 | `Get-NetTCPConnection -LocalPort 3307,8080,5173` | Không có tiến trình chiếm cổng | Đạt |

### Sự cố môi trường đang chặn trước Phase 2

1. **Docker Desktop chưa chạy**:
   - **Nguyên nhân**: Tiến trình Docker Desktop chưa được khởi động (cài đặt tại `C:\Users\Dell\AppData\Local\Programs\DockerDesktop\`), nên named pipe `//./pipe/dockerDesktopLinuxEngine` không tồn tại.
   - **Cách khắc phục**: Mở ứng dụng **Docker Desktop** trên Windows, đợi biểu tượng Docker ở khay hệ thống chuyển sang trạng thái **Engine running** (backend WSL2 sẵn sàng), sau đó xác nhận lại bằng lệnh `docker info`.
2. **Lưu ý về JDK 21**:
   - Lệnh `java` mặc định trong `PATH` đang trỏ tới JDK `23.0.2`, trong khi máy đã cài sẵn **Microsoft OpenJDK 21.0.12.1 LTS** tại `C:\Users\Dell\.jdks\ms-21.0.12.1`.
   - Khi chạy Maven Wrapper ở các phase sau, thiết lập `JAVA_HOME=C:\Users\Dell\.jdks\ms-21.0.12.1` (hoặc đặt biến môi trường `JAVA_HOME` hệ thống về đường dẫn này) để đảm bảo biên dịch và chạy đúng trên JDK 21.

---

## Phase 1: Khởi tạo repository & tài liệu kế hoạch

- **Trạng thái**: Hoàn thành
- **Công việc đã làm**:
  - Khởi tạo cấu trúc thư mục gốc: `docs/`, `docs/adr/`, `docs/api/`, `backend/`, `frontend/`.
  - Tạo `.gitignore` theo đúng quy định mục 11 (`.env`, `target/`, `node_modules/`, `dist/`, `.idea/`, `*.iml`, `.DS_Store`, ...).
  - Copy tài liệu nghiệp vụ `RestaurantHub_Mo_ta_du_an_v2.docx` vào `docs/mo-ta-du-an.docx` và đọc toàn bộ nội dung trước khi lập kế hoạch.
  - Viết `docs/plan.md` chi tiết cho 9 phase, 17 module, 33 bảng.
  - Tạo `docs/progress.md` ghi nhận kết quả kiểm tra môi trường.
  - Khởi tạo Git repository với nhánh `main` và `develop`.
- **Kiểm tra Phase 1**:
  - Xác nhận đủ thư mục, `docs/mo-ta-du-an.docx`, `docs/plan.md`, `docs/progress.md`, `.gitignore`, trạng thái `git status` sạch sau khi commit.
- **Bước tiếp theo**: Đang **dừng trước Phase 2** theo đúng nguyên tắc mục 0 & mục 2, chờ người dùng mở **Docker Desktop** và xác nhận `docker info` chạy thành công.
