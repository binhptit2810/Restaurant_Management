# Phân công trách nhiệm 17 Module & Nhánh Git — Nhóm 03 (7 thành viên)

Đồng bộ theo kế hoạch 4 tuần (`09/12/2026 – 05/01/2027`) tại `docs/mo-ta-du-an-chi-tiet.md` và file Excel theo dõi dự án [Quản lý nhà hàng_03.xlsx](https://docs.google.com/spreadsheets/d/1YNUZjK8sPcpNuxT2eI_R7e5fpDchHkFA/edit?gid=142595411#gid=142595411).

## 1. Danh sách thành viên & Nhánh Git

| Mã TV | Họ và tên | Vai trò nhóm | Nhánh Git chính | Nhánh tính năng mẫu |
| --- | --- | --- | --- | --- |
| Thành viên 1 | **Cao Chí Thiện** *(Thiện)* | Thành viên | `dev/thien` | `feat/thien/reservations`, `feat/thien/audit-log` |
| Thành viên 2 | **Vũ Đức Huy Hoàng** *(Hoàng)* | Thành viên | `dev/hoang` | `feat/hoang/orders`, `feat/hoang/pickup-slots` |
| Thành viên 3 | **Đỗ Tiến Đạt** *(Đạt)* | Thành viên | `dev/dat` | `feat/dat/kitchen-kds`, `feat/dat/realtime-stomp` |
| Thành viên 4 | **Tô Anh Tuấn** *(Tuấn)* | Thành viên | `dev/tuan` | `feat/tuan/vietqr`, `feat/tuan/revenue-report` |
| Thành viên 5 | **Đỗ Đức Mạnh** *(Mạnh)* | Thành viên | `dev/manh` | `feat/manh/inventory`, `feat/manh/vouchers`, `feat/manh/pairings` |
| Thành viên 6 | **Trang** | Thành viên | `dev/trang` | `feat/trang/delivery-gps`, `feat/trang/offline-queue` |
| Thành viên 7 | **Đặng Thanh Bình** *(Bình)* | **Trưởng nhóm** | `dev/binh` | `feat/binh/customer-ui`, `feat/binh/chatbot` |

## 2. Quyền sở hữu Module & Bảng dữ liệu

| Module | Bảng sở hữu | Thành viên phụ trách | Nhánh Git | Phạm vi chính |
| --- | --- | --- | --- | --- |
| `auth` | `refresh_tokens` | **Thiện** (TV1) | `dev/thien` | 7 cổng đăng nhập riêng, đăng ký `CUSTOMER`, JWT, xoay vòng refresh token, logout, giới hạn gọi API (6.9) |
| `user` | `users`, `roles`, `user_roles` | **Thiện** (TV1) | `dev/thien` | `ADMIN` tạo tài khoản 6 vai trò nhân viên, quản lý tài khoản, gán & thu hồi vai trò |
| `table` | `restaurant_tables`, `dining_sessions`, `reservations` | **Thiện** (TV1) | `dev/thien` | Sơ đồ bàn, mở/đóng lượt phục vụ, cấp mã lượt, đặt bàn trước chống trùng (6.2), giao diện lễ tân |
| `audit` | `audit_logs` | **Thiện** (TV1) | `dev/thien` | Nhật ký thao tác bất biến cho hoàn tiền, xác nhận thanh toán, đổi giá/vai trò, phân công giao, chốt ca (6.11) |
| `menu` | `menu_categories`, `menu_items`, `restaurant_info` | **Hoàng** (TV2) | `dev/hoang` | CRUD nhóm món, món ăn, giá, ảnh, trạng thái còn bán, giao diện quản trị thực đơn, thông tin nhà hàng |
| `order` | `orders`, `order_items`, `order_status_history`, `pickup_slots` | **Hoàng** (TV2) | `dev/hoang` | Tạo đơn tại bàn/đến lấy/giao hàng, giới hạn khung giờ & khóa suất cuối (6.3), lễ tân xác nhận/hủy đơn online, lịch sử đơn & đặt lại đơn cũ |
| `idempotency` | `idempotency_keys` | **Hoàng** (TV2) *(phối hợp **Tuấn**)* | `dev/hoang` | Cơ chế dùng chung chống gửi trùng `POST /api/orders` và `POST /api/invoices/{id}/payments/qr` bằng `Idempotency-Key` (6.10) |
| `loyalty` | `loyalty_accounts`, `loyalty_transactions` | **Hoàng** (TV2) *(Làm nếu kịp)* | `dev/hoang` | Tích điểm sau thanh toán (nhận sự kiện từ **Tuấn**), đổi điểm lấy voucher, hạng Đồng/Bạc/Vàng (6.15) |
| `review` | `reviews` | **Hoàng** (TV2) *(Làm nếu kịp)* | `dev/hoang` | Đánh giá đơn hàng của khách |
| `kitchen` | `kitchen_tickets` | **Đạt** (TV3) | `dev/dat` | Gọi món tại bàn, màn hình bếp KDS ưu tiên giờ lấy, cập nhật trạng thái món, phục vụ bàn, đóng gói & mã lấy món, Docker Compose & triển khai HTTPS |
| `notification` | `notifications` | **Đạt** (TV3) *(**Thiện** bảo mật WS)* | `dev/dat` | Thông báo thời gian thực WebSocket STOMP + fallback polling 5 giây (6.8) |
| `payment` | `invoices`, `payments`, `refunds`, `shifts` | **Tuấn** (TV4) | `dev/tuan` | Hóa đơn, gộp lượt tại bàn, tiền mặt, VietQR (6.4), chuyển thiếu, chờ hoàn tiền, hoàn tiền, đối soát COD, mở/chốt ca |
| `inventory` | `ingredients`, `recipes`, `stock_movements` | **Mạnh** (TV5) | `dev/manh` | Nhập kho, định lượng công thức, trừ kho khi bếp nấu, cảnh báo tồn thấp (6.6), hao hụt & dự báo nguyên liệu (6.16 — làm nếu kịp) |
| `promotion` | `vouchers`, `voucher_usages` | **Mạnh** (TV5) | `dev/manh` | Tạo & kiểm tra mã giảm giá theo phần trăm/số tiền, hạn dùng, đơn tối thiểu, lượt dùng tối đa (6.5) |
| `report` | *(không có bảng riêng, đọc tổng hợp)* | **Tuấn** (tài chính) & **Mạnh** (vận hành + gợi ý món 6.12) | `dev/tuan`, `dev/manh` | **Tuấn**: doanh thu ngày/ca/loại đơn, hoàn tiền, COD chờ đối soát, xuất Excel *(làm nếu kịp)*. **Mạnh**: món bán chạy, đơn hủy, thời gian chuẩn bị, tồn thấp, API gợi ý món đi kèm (6.12) |
| `delivery` | `delivery_zones`, `deliveries`, `delivery_locations` | **Trang** (TV6) | `dev/trang` | Khu vực & phí giao, phân công người giao kèm gợi ý 3 người gần nhất, GPS, ETA Haversine (6.13), cảnh báo dữ liệu cũ > 45s, app ngoại tuyến 500 điểm (6.14) |
| `chatbot` | *(không có bảng riêng, đọc từ `menu` API)* | **Bình** (TV7) | `dev/binh` | Chatbox tìm món tiếng Việt (6.1, nhớ ngữ cảnh 5 lượt làm nếu kịp) & toàn bộ giao diện khách hàng (thực đơn, giỏ hàng, đặt bàn, theo dõi đơn, bản đồ, ETA, hiển thị gợi ý món) |

## 3. Nguyên tắc phối hợp

- Mỗi thành viên làm việc trên nhánh `dev/<ten>` (hoặc nhánh con `feat/<ten>/<tinh-nang>`) và tạo Pull Request gộp vào `develop`.
- Chỉ chủ module mới chỉnh sửa migration/entity/repository của bảng thuộc module đó; giao tiếp giữa các module chỉ đi qua package `api` hoặc `event`.
- Luôn chạy `./mvnw verify` (ArchUnit + Testcontainers) và `npm run lint && npm run test && npm run build` trước khi mở Pull Request.
