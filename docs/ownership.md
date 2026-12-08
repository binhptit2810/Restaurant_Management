# Phân công trách nhiệm 17 Module — Nhóm 7 thành viên

Phân công tuân theo tài liệu nghiệp vụ `docs/mo-ta-du-an.docx` (phiên bản v2) và bảng phân rã module mục 5.3.

## 1. Quyền sở hữu Module & Bảng dữ liệu

| Module | Bảng sở hữu | Thành viên phụ trách | Phạm vi chính |
| --- | --- | --- | --- |
| `auth` | `refresh_tokens` | **Thành viên 1** | Đăng nhập, đăng ký, JWT, xoay vòng refresh token, logout, giới hạn tốc độ gọi API (6.9) |
| `user` | `users`, `roles`, `user_roles` | **Thành viên 1** | Quản lý tài khoản nhân viên, gán và thu hồi 7 vai trò |
| `table` | `restaurant_tables`, `dining_sessions`, `reservations` | **Thành viên 1** | Sơ đồ bàn, mở/đóng lượt phục vụ, cấp mã lượt, đặt bàn trước chống trùng (6.2) |
| `audit` | `audit_logs` | **Thành viên 1** | Nhật ký thao tác bất biến cho hoàn tiền, xác nhận thanh toán, đổi giá/vai trò, chốt ca (6.11) |
| `menu` | `menu_categories`, `menu_items`, `restaurant_info` | **Thành viên 2** | CRUD nhóm món, món ăn, giá, ảnh, trạng thái còn bán, thông tin nhà hàng, dữ liệu gợi ý món đi kèm (6.12) |
| `order` | `orders`, `order_items`, `order_status_history`, `pickup_slots` | **Thành viên 2** | Tạo đơn tại bàn/đến lấy/giao hàng, giới hạn khung giờ lấy (6.3), lễ tân xác nhận/hủy đơn online |
| `loyalty` | `loyalty_accounts`, `loyalty_transactions` | **Thành viên 2** | Tích điểm sau thanh toán, đổi điểm lấy voucher, hạng thành viên Đồng/Bạc/Vàng (6.15) |
| `review` | `reviews` | **Thành viên 2** | Đánh giá đơn hàng của khách |
| `idempotency` | `idempotency_keys` | **Thành viên 2** *(phối hợp Thành viên 4)* | Chống gửi trùng `POST /api/orders` và `POST /api/invoices/{id}/payments/qr` bằng `Idempotency-Key` (6.10) |
| `kitchen` | `kitchen_tickets` | **Thành viên 3** | Màn hình bếp (KDS), hàng đợi ưu tiên giờ lấy, cập nhật trạng thái món, phục vụ bàn & đóng gói bàn giao |
| `notification` | `notifications` | **Thành viên 3** *(Thành viên 1 hỗ trợ bảo mật WS)* | Thông báo thời gian thực qua WebSocket STOMP cho bếp, phục vụ, lễ tân, khách (6.8) |
| `payment` | `invoices`, `payments`, `refunds`, `shifts` | **Thành viên 4** | Hóa đơn, gộp lượt tại bàn, tiền mặt, VietQR (6.4), chuyển thiếu, hoàn tiền, đối soát COD, mở/chốt ca |
| `inventory` | `ingredients`, `recipes`, `stock_movements` | **Thành viên 5** | Nhập kho, định lượng công thức, trừ kho khi bếp nấu, cảnh báo tồn thấp, hao hụt (6.6), dự báo nguyên liệu (6.16) |
| `promotion` | `vouchers`, `voucher_usages` | **Thành viên 5** | Tạo & kiểm tra mã giảm giá (phần trăm/số tiền, hạn dùng, đơn tối thiểu, lượt dùng tối đa) (6.5) |
| `report` | *(không có bảng riêng, đọc tổng hợp)* | **Thành viên 5** | Doanh thu theo ngày/ca/loại đơn, món bán chạy, đơn hủy, hoàn tiền, COD, tồn kho, xuất Excel (6.7) |
| `delivery` | `delivery_zones`, `deliveries`, `delivery_locations` | **Thành viên 6** | Khu vực & phí giao, phân công người giao gợi ý gần nhất, GPS, ETA Haversine (6.13), app người giao ngoại tuyến (6.14) |
| `chatbot` | *(không có bảng riêng, đọc từ `menu` API)* | **Thành viên 7** | Chatbox tìm món tiếng Việt có ngữ cảnh (6.1), toàn bộ giao diện khách hàng & gợi ý món đi kèm (6.12) |

## 2. Nguyên tắc phối hợp

- Thành viên nào sở hữu module nào chịu trách nhiệm duy nhất đối với các bảng và migration của module đó.
- Khi cần đọc dữ liệu từ module khác, yêu cầu chủ module đó mở interface facade và DTO `record` trong package `modules.<target>.api` hoặc phát sự kiện trong `modules.<target>.event`.
- Luôn chạy `./mvnw verify` (gồm ArchUnit + Testcontainers) và `npm run lint && npm run test && npm run build` trước khi mở Pull Request vào nhánh `develop`.
