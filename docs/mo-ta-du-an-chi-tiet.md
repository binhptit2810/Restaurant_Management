# RESTAURANTHUB — MÔ TẢ DỰ ÁN, PHÂN CÔNG 7 THÀNH VIÊN & KẾ HOẠCH 4 TUẦN (09/12/2026 – 05/01/2027)

> **Thông tin chung**: **Nhóm 03** · **Trưởng nhóm**: Đặng Thanh Bình · **GVHD**: Nguyễn Quảng An · **Repository**: [github.com/binhptit2810/Restaurant_Management](https://github.com/binhptit2810/Restaurant_Management) · **Bảng theo dõi tiến độ (Excel / Google Drive)**: [Quản lý nhà hàng_03.xlsx](https://docs.google.com/spreadsheets/d/1YNUZjK8sPcpNuxT2eI_R7e5fpDchHkFA/edit?gid=142595411#gid=142595411)
>
> **Tóm tắt nhanh**: **4 tuần** (làm việc Thứ Hai – Thứ Sáu, nghỉ Thứ Bảy & Chủ Nhật, nghỉ lễ 01/01/2027 → **19 ngày làm việc**) · **7 thành viên** · **7 vai trò hệ thống** · **3 hình thức phục vụ** · **17 module** · **33 bảng MySQL**.
>
> **Cập nhật phiên bản này**:
> - Gán đầy đủ họ tên cho 7 thành viên (**Cao Chí Thiện, Vũ Đức Huy Hoàng, Đỗ Tiến Đạt, Tô Anh Tuấn, Đỗ Đức Mạnh, Trang, Đặng Thanh Bình**) và tên nhánh Git tương ứng để quản lý trên GitHub.
> - Đồng bộ kế hoạch rút gọn 4 tuần theo từng ngày từ **Thứ Tư 09/12/2026** đến bàn giao **Thứ Ba 05/01/2027** (chia đều khối lượng 15–16 ngày công bắt buộc/người) và đồng bộ 100% với file Excel quản lý dự án trên Google Drive.
> - Đồng bộ với base project thực tế đã khởi tạo: **33 bảng MySQL** (31 bảng tài liệu + `refresh_tokens` và `restaurant_info`), **7 cổng đăng nhập riêng theo vai trò**, chỉ `CUSTOMER` tự đăng ký, `ADMIN` tạo tài khoản cho 6 vai trò nhân viên.

---

## 0. Danh sách 7 thành viên & Nhánh Git trên GitHub

| STT | Mã TV | Họ và tên | Mảng phụ trách chính | Module Backend sở hữu | Nhánh Git chính | Quy ước nhánh con |
| --- | --- | --- | --- | --- | --- | --- |
| 1 | Thành viên 1 | **Cao Chí Thiện** *(Thiện)* | Tài khoản, bảo mật, bàn, đặt bàn, nhật ký thao tác | `auth`, `user`, `table`, `audit` | `dev/thien` | `feat/thien/<tinh-nang>` |
| 2 | Thành viên 2 | **Vũ Đức Huy Hoàng** *(Hoàng)* | Thực đơn, đơn hàng, Idempotency-Key, lịch sử đơn, tích điểm | `menu`, `order`, `idempotency`, `loyalty`, `review` | `dev/hoang` | `feat/hoang/<tinh-nang>` |
| 3 | Thành viên 3 | **Đỗ Tiến Đạt** *(Đạt)* | Gọi món tại bàn, bếp (KDS), phục vụ, thông báo realtime, Docker/HTTPS | `kitchen`, `notification` (+ hạ tầng triển khai) | `dev/dat` | `feat/dat/<tinh-nang>` |
| 4 | Thành viên 4 | **Tô Anh Tuấn** *(Tuấn)* | Hóa đơn, thanh toán VietQR/tiền mặt/COD, hoàn tiền, ca làm, báo cáo tài chính | `payment`, `report` *(tài chính)* | `dev/tuan` | `feat/tuan/<tinh-nang>` |
| 5 | Thành viên 5 | **Đỗ Đức Mạnh** *(Mạnh)* | Kho nguyên liệu, định lượng, mã giảm giá, báo cáo vận hành, API gợi ý món | `inventory`, `promotion`, `report` *(vận hành)* | `dev/manh` | `feat/manh/<tinh-nang>` |
| 6 | Thành viên 6 | **Trang** | Giao hàng, GPS, gợi ý người giao gần nhất, ETA, chế độ ngoại tuyến | `delivery` | `dev/trang` | `feat/trang/<tinh-nang>` |
| 7 | Thành viên 7 | **Đặng Thanh Bình** *(Bình — Trưởng nhóm)* | Giao diện khách hàng (web/mobile), bản đồ, giỏ hàng, chatbox tìm món | `chatbot` (+ Frontend khách hàng) | `dev/binh` | `feat/binh/<tinh-nang>` |

---

## 1. Thông tin dự án

### 1.1 Mục tiêu

Hệ thống **RestaurantHub** được xây dựng nhằm hỗ trợ trọn vẹn các nghiệp vụ sau:
- Ăn tại bàn (`DINE_IN`)
- Đặt món online đến lấy (`PICKUP`)
- Đặt món giao tận nơi (`DELIVERY`)
- Theo dõi vị trí nhân viên giao hàng và thời gian giao dự kiến (ETA)
- Thanh toán bằng VietQR, tiền mặt và thu hộ (COD)
- Chatbox hỗ trợ tìm món bằng tiếng Việt tự nhiên
- Quản lý thực đơn, kho nguyên liệu, bàn, hóa đơn, ca thu ngân, nhật ký thao tác và báo cáo

**Ba yêu cầu xuyên suốt bắt buộc**:
1. Phân quyền chặt chẽ theo 7 vai trò ở tầng backend (mỗi vai trò có cổng đăng nhập riêng; chỉ `CUSTOMER` tự đăng ký; `ADMIN` tạo tài khoản cho 6 vai trò nhân viên).
2. Không tạo đơn hàng hoặc giao dịch thanh toán trùng khi khách hoặc nhân viên bấm lặp (`Idempotency-Key`).
3. Chỉ ghi nhận tọa độ GPS khi nhân viên giao hàng đang giao đơn; dừng nhận ngay khi đơn chuyển sang **Đã giao** hoặc **Giao thất bại**.

### 1.2 Công nghệ sử dụng

| Thành phần | Công nghệ (Base project hiện tại) |
| --- | --- |
| Frontend | React `19.1`, Vite `6.4`, TypeScript `5.8`, Tailwind CSS `4.1`, React Router `7.6`, TanStack Query, Axios, React Hook Form + Zod |
| Backend | Java `21` LTS, Spring Boot `3.5.16` (Modular Monolith 17 module, Maven Wrapper `3.3.4`, không Lombok/MapStruct) |
| Bảo mật | Spring Security stateless + JWT HS256 (15 phút, JJWT `0.13.0`) + Refresh token 256-bit xoay vòng qua cookie `HttpOnly` (SHA-256 trong DB) + Rate Limiter |
| Thời gian thực | WebSocket theo giao thức STOMP (`/ws` xác thực JWT ở frame `CONNECT`, broker `/topic` & `/queue`, client `@stomp/stompjs`) |
| ORM & Migration | Spring Data JPA (`open-in-view: false`, `ddl-auto: validate`) + Flyway (`flyway-core`, `flyway-mysql`) |
| Cơ sở dữ liệu | MySQL `8.4` chạy trong Docker Desktop (host port `3307`, `utf8mb4_unicode_ci`, UTC `+00:00`) |
| Bản đồ | Leaflet `1.9` + `react-leaflet` `5.0` (OpenStreetMap, bọc trong `MapView`) và Google Maps URL chỉ đường |
| Định vị | Geolocation API trên điện thoại nhân viên giao hàng (có hàng đợi ngoại tuyến tối đa 500 điểm) |
| Kiểm thử | JUnit 5, Mockito, Testcontainers MySQL `8.4`, ArchUnit `1.5.1` (backend); Vitest + React Testing Library + ESLint (frontend) |
| Tài liệu API | Swagger / springdoc-openapi `2.10.1` (`/swagger-ui.html`, `/v3/api-docs`, xuất `docs/api/openapi.json`) |
| Triển khai | Máy chủ có HTTPS, đóng gói bằng Docker Compose (dùng chung cho môi trường phát triển của nhóm) |
| Xuất báo cáo | CSV mặc định (`CsvReportExporter`); nâng cấp Apache POI xuất Excel `.xlsx` (làm nếu kịp) |

### 1.3 Thời gian và nguyên tắc làm việc

- **Thời gian**: 4 tuần, từ **Thứ Tư 09/12/2026** đến **Thứ Ba 05/01/2027**. Mỗi tuần có 5 ngày làm việc (Thứ Hai – Thứ Sáu), không làm Thứ Bảy và Chủ Nhật.
- **Ngày nghỉ lễ**: **Thứ Sáu 01/01/2027** (Tết Dương lịch) nghỉ, nên Tuần 4 có 4 ngày làm việc. Tổng dự án có **19 ngày làm việc**.
- **Chốt tính năng (Feature Freeze)**: hết ngày **Thứ Ba 29/12/2026** (cuối Tuần 3). Tuần 4 chỉ kiểm thử, sửa lỗi, triển khai HTTPS và bàn giao.
- **Cách chia việc**: mỗi thành viên làm trọn một mảng nghiệp vụ gồm backend và giao diện nhân viên của mảng đó; riêng **Bình (TV7)** tập trung toàn bộ giao diện khách hàng và chatbox.
- **Nguyên tắc cắt giảm khi trễ**: cắt theo thứ tự ưu tiên mục 6 & mục 8.7 (**không bao giờ cắt thời gian kiểm thử**).

---

## 2. Bảy vai trò & Cổng đăng nhập trong hệ thống

> **Quy định phân quyền tài khoản**:
> - Mỗi vai trò có **1 trang đăng nhập riêng** (backend xác thực `expectedRole` ở `POST /api/auth/login`, sai cổng vai trò trả `403 ACCESS_DENIED`).
> - Chỉ vai trò **`CUSTOMER`** được tự đăng ký tại `/register` (`POST /api/auth/register`).
> - Vai trò **`ADMIN`** quản lý và tạo tài khoản cho 6 vai trò còn lại tại `/admin/users` (`POST /api/admin/users`, `GET /api/admin/users`).

| Vai trò | Mã quyền (`ROLE_*`) | Cổng đăng nhập | Tự đăng ký | Nhiệm vụ chính |
| --- | --- | --- | --- | --- |
| Quản trị | `ADMIN` | `/admin/login` | Không | Tạo/quản lý tài khoản nhân viên, gán và thu hồi vai trò, quản lý bàn, thực đơn, nguyên liệu, phí giao, mã giảm giá, xem nhật ký thao tác và báo cáo |
| Lễ tân | `RECEPTIONIST` | `/reception/login` | Không | Xếp bàn, mở lượt phục vụ, xác nhận đơn online, xác nhận đặt bàn và phân công người giao hàng |
| Đầu bếp | `CHEF` | `/kitchen/login` | Không | Nhận phiếu món, xem ghi chú, ưu tiên đơn sắp đến giờ lấy và cập nhật trạng thái chế biến |
| Phục vụ | `WAITER` | `/waiter/login` | Không | Ghi món, gửi món xuống bếp, mang món ra bàn, đóng gói đơn online, kiểm tra mã lấy món và bàn giao đơn |
| Khách hàng | `CUSTOMER` | `/login` | **Có (`/register`)** | Xem thông tin/bản đồ quán, xem thực đơn, dùng chatbox, đặt bàn, đặt món (tại bàn/đến lấy/giao hàng), thanh toán và theo dõi đơn |
| Thu ngân | `CASHIER` | `/cashier/login` | Không | Lập hóa đơn, gộp món tại bàn, tạo VietQR, xác nhận thanh toán tiền mặt/chuyển khoản/COD, xử lý hoàn tiền, mở ca và chốt ca |
| Nhân viên giao hàng | `DELIVERY_DRIVER` | `/driver/login` | Không | Đăng nhập trên điện thoại, nhận đơn, mở chỉ đường, gửi tọa độ GPS (hỗ trợ ngoại tuyến), cập nhật trạng thái giao và ghi tiền thu hộ |

---

## 3. Các hình thức phục vụ

### 3.1 Ăn tại bàn (`DINE_IN`)
- **Luồng xử lý**: `Lễ tân mở bàn → Khách hoặc phục vụ gọi món → Phục vụ xác nhận → Bếp chế biến → Phục vụ mang món → Thu ngân thanh toán → Đóng bàn`
- **Chức năng chính**: Mở bàn, cấp mã lượt phục vụ, gọi món và gọi thêm món, ghi chú món, gửi món xuống bếp, theo dõi trạng thái món, gộp nhiều lượt gọi vào một hóa đơn, thanh toán tiền mặt hoặc VietQR, đóng bàn sau khi thanh toán.

### 3.2 Đặt món online đến lấy (`PICKUP`)
- **Luồng xử lý**: `Khách chọn món → Chọn giờ lấy → Lễ tân xác nhận → Bếp chuẩn bị → Phục vụ đóng gói → Khách nhận bằng mã lấy món`
- **Chức năng chính**: Chọn hình thức "Tự đến lấy", chọn giờ nhận món, giới hạn số đơn mỗi khung giờ (`pickup_slots`), thanh toán trước bằng VietQR hoặc trả tại quán, nhận mã lấy món (`pickup_code`), theo dõi trạng thái đơn, xem địa chỉ và nút mở Google Maps chỉ đường đến quán, phục vụ đối chiếu mã trước khi giao món.
- *Lưu ý*: Đơn tự đến lấy chỉ hiển thị vị trí quán và nút chỉ đường; không theo dõi vị trí khách hàng.

### 3.3 Đặt món giao tận nơi (`DELIVERY`)
- **Luồng xử lý**: `Khách nhập địa chỉ → Hệ thống tính phí giao → Lễ tân xác nhận → Phân công người giao → Bếp chuẩn bị → Phục vụ đóng gói → Người giao nhận đơn → Khách theo dõi vị trí & ETA → Giao thành công → Thu ngân đối soát`
- **Chức năng chính**: Nhập địa chỉ giao hàng, chọn khu vực giao (`delivery_zones`), tính phí giao, chọn thanh toán trước (VietQR) hoặc trả khi nhận (COD), phân công người giao kèm gợi ý 3 người rảnh gần quán nhất (6.13), theo dõi trạng thái giao & vị trí gần đúng trên bản đồ cùng ETA, ghi nhận giao thất bại và tiền thu hộ (`cod_amount`).

---

## 4. Chức năng chi tiết của từng vai trò

### 4.1 Quản trị (`ADMIN`)
- Tạo và quản lý tài khoản nhân viên (6 vai trò nhân viên), gán và thu hồi vai trò
- Quản lý bàn, quản lý nhóm món và món ăn (giá, ảnh, trạng thái còn bán)
- Quản lý nguyên liệu và khai báo định lượng món (`recipes`)
- Quản lý khu vực giao và cấu hình phí giao
- Tạo và quản lý mã giảm giá (`vouchers`)
- Xem báo cáo doanh thu, món bán chạy, tồn kho, hoàn tiền, COD chờ đối soát
- Xem nhật ký thao tác bất biến (6.11)
- Xem dự báo nguyên liệu cần nhập *(làm nếu kịp — 6.16)* và cấu hình tích điểm *(làm nếu kịp — 6.15)*

### 4.2 Lễ tân (`RECEPTIONIST`)
- Xem sơ đồ bàn (bàn trống, bàn đang phục vụ), mở bàn, cấp mã lượt phục vụ
- Xác nhận hoặc từ chối yêu cầu đặt bàn trước
- Xác nhận hoặc hủy đơn online (kiểm tra giờ lấy, kiểm tra địa chỉ giao)
- Phân công nhân viên giao hàng (xem gợi ý 3 người gần nhất), đổi người giao khi cần
- Theo dõi các đơn đang xử lý và nhận thông báo đơn online / đặt bàn mới theo thời gian thực

### 4.3 Đầu bếp (`CHEF`)
- Xem hàng đợi món, ưu tiên đơn sắp đến giờ lấy; lọc đơn tại bàn, đến lấy và giao hàng
- Xem ghi chú món của khách, xem thời gian chờ của từng món
- Nhận phiếu món mới ngay khi phục vụ gửi xuống
- Cập nhật trạng thái món: `PENDING` → `COOKING` → `READY` → `SERVED` (hoặc `CANCELLED`), báo món hết

### 4.4 Phục vụ (`WAITER`)
- Ghi món thay khách, kiểm tra yêu cầu gọi món, gửi món xuống bếp
- Theo dõi món sẵn sàng, nhận thông báo khi món chuyển sang `READY`, xác nhận đã mang món ra (`SERVED`)
- Đóng gói đơn online, kiểm tra mã lấy món cho khách đến lấy, bàn giao đơn cho nhân viên giao hàng
- Báo sai món hoặc thiếu món

### 4.5 Khách hàng (`CUSTOMER`)
- Tự đăng ký tại `/register` và đăng nhập tại `/login`
- Xem thông tin nhà hàng, bản đồ Leaflet, giờ mở cửa và mở chỉ đường đến quán
- Xem thực đơn, tìm món theo tên (không phân biệt dấu), nhóm món và giá; dùng chatbox tìm món (6.1)
- Thêm món vào giỏ, xem gợi ý món đi kèm (6.12), ghi chú món, chọn hình thức phục vụ, áp dụng mã giảm giá
- Đặt bàn trước (6.2), thanh toán VietQR (6.4)
- Theo dõi đơn, xem vị trí người giao & ETA (6.13), xem lịch sử đơn, đặt lại đơn cũ
- Đánh giá đơn hàng *(làm nếu kịp)*, xem điểm tích lũy & hạng thành viên *(làm nếu kịp — 6.15)*

### 4.6 Thu ngân (`CASHIER`)
- Xem hóa đơn chờ thanh toán, gộp nhiều lượt gọi tại bàn vào một hóa đơn
- Tạo QR thanh toán VietQR (kèm `Idempotency-Key` chống trùng), ghi nhận tiền mặt, xác nhận chuyển khoản, ghi nhận khoản chuyển thiếu
- Ghi nhận và đối soát tiền thu hộ (COD) từ người giao
- Hỗ trợ trạng thái chờ hoàn tiền và xử lý hoàn tiền
- Mở ca, chốt ca và đối chiếu tiền thực tế với hệ thống

### 4.7 Nhân viên giao hàng (`DELIVERY_DRIVER`)
- Đăng nhập trên điện thoại tại `/driver/login`
- Xem danh sách đơn được phân công, địa chỉ, số điện thoại khách và mở chỉ đường
- Nhận đơn, bấm **Bắt đầu giao**, cấp quyền truy cập vị trí GPS và gửi tọa độ định kỳ
- Lưu tạm tọa độ ngoại tuyến khi mất mạng (tối đa ~500 điểm) và tự đồng bộ lại theo `recordedAt` khi có mạng (6.14)
- Cập nhật trạng thái đang giao, xác nhận đã giao, ghi lý do giao thất bại, ghi số tiền thu hộ (COD), báo sự cố giao hàng

---

## 5. Theo dõi vị trí giao hàng

### 5.1 Dữ liệu ghi nhận (`delivery_locations`)

| Trường dữ liệu | Ý nghĩa |
| --- | --- |
| `deliveryId` | Mã chuyến giao hàng |
| `latitude` | Vĩ độ (`DECIMAL(10,7)`) |
| `longitude` | Kinh độ (`DECIMAL(10,7)`) |
| `accuracy` | Độ chính xác / sai số của tọa độ (mét) |
| `recordedAt` | Thời điểm thiết bị ghi nhận vị trí (UTC) |
| `receivedAt` | Thời điểm hệ thống nhận được dữ liệu (UTC) |

Khi mất mạng, app lưu tạm điểm GPS và gửi lại theo đúng thứ tự `recordedAt`; server giữ nguyên `recordedAt` gốc dù `receivedAt` muộn hơn (xem mục 6.14).

### 5.2 Khách hàng có thể xem
- Vị trí gần nhất của nhân viên giao hàng và vòng sai số tương đối
- Thời gian cập nhật cuối (hiển thị theo `Asia/Ho_Chi_Minh`)
- Trạng thái chuyến giao và thời gian giao dự kiến (ETA), cập nhật mỗi khi có điểm mới
- Thông báo cảnh báo khi dữ liệu GPS đã cũ

### 5.3 Quy tắc dữ liệu cũ & dừng nhận GPS
- Nếu quá **45 giây** không có điểm mới, hiển thị: *"Vị trí được cập nhật lần cuối lúc HH:mm"*.
- Khi đơn chuyển sang **Đã giao (`DELIVERED`)** hoặc **Giao thất bại (`FAILED`)**, hệ thống **dừng nhận vị trí ngay lập tức**.

---

## 6. Mười sáu chức năng nâng cao (6.1 – 6.16)

| Mục | Tính năng | Người phụ trách | Mức ưu tiên | Hạn (2026) |
| --- | --- | --- | --- | --- |
| **6.1** | Chatbox tìm món | **Bình** (TV7) | Bắt buộc *(nhớ ngữ cảnh 5 lượt: Làm nếu kịp)* | 29/12 |
| **6.2** | Đặt bàn trước (chặn đặt trùng bàn & giờ) | **Thiện** (TV1) + **Bình** (TV7 hỗ trợ UI khách) | Nên làm | 28/12 |
| **6.3** | Giới hạn đơn đến lấy theo khung giờ & giữ suất cuối | **Hoàng** (TV2) | Bắt buộc | 24/12 |
| **6.4** | Thanh toán VietQR (chống trùng, chuyển thiếu, chờ hoàn tiền) | **Tuấn** (TV4) | Bắt buộc | 28/12 |
| **6.5** | Mã giảm giá (% / số tiền, hạn dùng, đơn tối thiểu, giới hạn lượt) | **Mạnh** (TV5) | Bắt buộc | 24/12 |
| **6.6** | Kho nguyên liệu (nhập kho, định lượng, trừ kho khi nấu, cảnh báo tồn thấp) | **Mạnh** (TV5) | Bắt buộc *(theo dõi hao hụt: Làm nếu kịp)* | 22/12 |
| **6.7** | Báo cáo (tài chính + vận hành) | **Tuấn** (TV4: tài chính) & **Mạnh** (TV5: vận hành) | Bắt buộc *(xuất Excel: Làm nếu kịp)* | 29/12 |
| **6.8** | Thông báo thời gian thực (WebSocket STOMP + fallback polling 5s) | **Đạt** (TV3) + **Thiện** (TV1 bảo mật WS) | Nên làm | 28/12 |
| **6.9** | Bảo mật nâng cao: JWT, refresh token, phân quyền 7 cổng, giới hạn gọi API | **Thiện** (TV1) | Bắt buộc *(giới hạn gọi API: Nên làm)* | 15/12 *(rate limit: 29/12)* |
| **6.10** | Chống gửi trùng bằng `Idempotency-Key` (`POST /api/orders` & `/payments/qr`) | **Hoàng** (TV2: cơ chế chung & đơn) + **Tuấn** (TV4: QR) | Bắt buộc | 24/12 |
| **6.11** | Nhật ký thao tác bất biến (`audit_logs`) | **Thiện** (TV1) | Nên làm | 28/12 |
| **6.12** | Gợi ý món đi kèm (tối đa 3 món từ lịch sử 90 ngày) | **Mạnh** (TV5: tính dữ liệu & API) + **Bình** (TV7: UI) | Nên làm | 29/12 |
| **6.13** | Ước tính ETA (Haversine × 1.3 / 20 km/h) & gợi ý 3 người giao gần nhất | **Trang** (TV6) | Nên làm | 26/12 |
| **6.14** | Chế độ ngoại tuyến app người giao (hàng đợi 500 điểm GPS + trạng thái) | **Trang** (TV6) | Bắt buộc | 29/12 |
| **6.15** | Tích điểm & hạng thành viên (Đồng/Bạc/Vàng) | **Hoàng** (TV2) *(nhận event từ Tuấn; UI bởi Bình)* | Làm nếu kịp | 30/12 |
| **6.16** | Dự báo nhu cầu nguyên liệu (trung bình 7 ngày × định lượng) | **Mạnh** (TV5) | Làm nếu kịp | 31/12 |

> **Quy tắc chốt hạn**: Mọi mục **Bắt buộc** và **Nên làm** phải xong hết ngày **29/12/2026**; mục **Làm nếu kịp** chỉ thực hiện khi phần bắt buộc của chính thành viên đó đã xong và không kéo quá **31/12/2026**.

### Chi tiết kỹ thuật 16 tính năng nâng cao
- **6.1 Chatbox tìm món (Bình)**: phân tích tên món, nhóm món, mức giá, tình trạng còn bán, thành phần/loại món từ MySQL (đã có `ProductSearchParser` → `KeywordProductSearchParser`), bấm thêm vào giỏ. *Làm nếu kịp*: giữ ngữ cảnh 5 lượt hỏi gần nhất.
- **6.2 Đặt bàn trước (Thiện, Bình)**: chọn ngày/giờ, số người, kiểm tra bàn phù hợp, gửi yêu cầu, lễ tân xác nhận, khóa chống đặt trùng bàn & khung giờ.
- **6.3 Giới hạn đơn đến lấy (Hoàng)**: cấu hình `max_orders` mỗi `pickup_slots`, khách chỉ thấy khung giờ còn chỗ, khóa đồng thời khi hai khách đặt suất cuối cùng lúc (`@Version` / pessimistic lock).
- **6.4 Thanh toán VietQR (Tuấn)**: tạo QR theo số tiền & mã hóa đơn (`QrPaymentProvider` → `MockVietQrPaymentProvider`), thu ngân xác nhận sau khi đối chiếu thực nhận, chống trùng qua `Idempotency-Key`, ghi nhận chuyển thiếu và chờ hoàn tiền.
- **6.5 Mã giảm giá (Mạnh)**: phần trăm hoặc số tiền cố định, thời hạn, đơn tối thiểu, số lượt tối đa, kiểm tra toàn bộ điều kiện ở backend.
- **6.6 Kho nguyên liệu (Mạnh)**: nhập nguyên liệu, khai báo định lượng (`recipes`), trừ kho khi bếp bắt đầu làm món (nhận sự kiện từ Đạt), cảnh báo tồn thấp, lưu `stock_movements`. *Làm nếu kịp*: theo dõi hao hụt.
- **6.7 Báo cáo (Tuấn & Mạnh)**:
  - **Tuấn (tài chính)**: doanh thu theo ngày, ca, loại đơn; khoản hoàn tiền; tiền thu hộ (COD) chờ đối soát; xuất Excel Apache POI *(làm nếu kịp)*.
  - **Mạnh (vận hành)**: món bán chạy, đơn bị hủy, thời gian chuẩn bị trung bình, nguyên liệu tồn thấp.
- **6.8 Thông báo thời gian thực (Đạt, Thiện hỗ trợ bảo mật WS)**: Tuần 2 dùng polling 5 giây để luồng ăn tại bàn chạy ngay; Tuần 3 nâng cấp lên WebSocket STOMP (`/ws`, `/topic/kitchen`, `/topic/orders/{id}`), tự kết nối lại khi mất mạng và giữ polling 5 giây làm phương án dự phòng.
- **6.9 Bảo mật nâng cao (Thiện)**: Access token 15 phút + Refresh token cookie `HttpOnly` xoay vòng & thu hồi khi logout *(đã có sẵn ở base)*, giới hạn gọi API theo IP/tài khoản *(đã có sẵn cho login, mở rộng cho chatbox nếu cần)*, 7 cổng đăng nhập riêng & `ADMIN` cấp tài khoản nhân viên *(đã có sẵn ở base)*.
- **6.10 Chống gửi trùng bằng `Idempotency-Key` (Hoàng & Tuấn)**: áp dụng cho `POST /api/orders` và `POST /api/invoices/{id}/payments/qr`; khóa & kết quả lưu trong `idempotency_keys` (hạn 24 giờ), gửi lại cùng khóa trả kết quả cũ.
- **6.11 Nhật ký thao tác (Thiện)**: lưu người thực hiện, thao tác, thời điểm, IP, dữ liệu trước/sau cho hoàn tiền, xác nhận thanh toán, đổi giá, đổi vai trò, phân công người giao, chốt ca; bất biến (không sửa/xóa).
- **6.12 Gợi ý món đi kèm (Mạnh & Bình)**: tính cặp món thường gọi cùng trong 90 ngày gần nhất (tối đa 3 món còn bán), tính sẵn mỗi đêm kèm lệnh chạy thủ công cho demo (`GET /api/menu-items/{id}/pairings`).
- **6.13 ETA & gợi ý người giao gần nhất (Trang)**: `Haversine × 1.3 / 20 km/h` *(đã có `HaversineEtaCalculator` ở base)*, cập nhật mỗi điểm GPS mới, cảnh báo lễ tân nếu quá giờ dự kiến, gợi ý 3 người giao rảnh gần quán nhất.
- **6.14 Chế độ ngoại tuyến app người giao (Trang)**: lưu tạm tối đa ~500 điểm GPS khi mất mạng ("Đang chờ gửi"), gửi lại theo thứ tự `recordedAt` khi có mạng; xếp hàng trạng thái `DELIVERED`/`FAILED` cùng GPS và chỉ hiển thị cho khách sau khi server xác nhận.
- **6.15 Tích điểm & hạng thành viên (Hoàng, sự kiện từ Tuấn, UI từ Bình — Làm nếu kịp)**: cộng điểm sau thanh toán (ví dụ 10.000đ = 1 điểm), đổi điểm lấy voucher trong cùng giao dịch, hạng Đồng/Bạc/Vàng.
- **6.16 Dự báo nhu cầu nguyên liệu (Mạnh — Làm nếu kịp)**: trung bình bán 7 ngày × định lượng công thức, so với tồn kho hiện tại, cho phép điều chỉnh hệ số cuối tuần (tham khảo, không tự đặt hàng).

---

## 7. Bảng phân công chi tiết cho 7 thành viên (Ước lượng 15–16 ngày công bắt buộc/người)

| Thành viên | Mảng phụ trách | Nhiệm vụ chính (Bắt buộc & Nên làm) | Làm nếu kịp | Nhánh Git |
| --- | --- | --- | --- | --- |
| **1. Thiện** | Tài khoản, bảo mật, bàn và đặt bàn | Spring Security, 7 cổng đăng nhập riêng & chỉ `CUSTOMER` đăng ký, `ADMIN` tạo tài khoản 6 vai trò nhân viên, JWT & refresh token, giới hạn gọi API, quản lý tài khoản & 7 vai trò, nhật ký thao tác (6.11), quản lý bàn & sơ đồ bàn, mở/đóng lượt phục vụ, cấp mã lượt, đặt bàn trước & chặn đặt trùng (6.2), giao diện lễ tân (sơ đồ bàn, xác nhận đặt bàn), bảo mật kênh WebSocket | — | `dev/thien` |
| **2. Hoàng** | Thực đơn và đơn hàng | Nhóm món, món ăn, giá, ảnh, trạng thái còn bán (kèm giao diện quản trị thực đơn); tạo đơn tại bàn, đơn đến lấy và đơn giao; lễ tân xác nhận/hủy đơn online; giới hạn đơn theo khung giờ & giữ suất cuối (6.3); `Idempotency-Key` cho tạo đơn — cơ chế dùng chung (6.10); áp mã giảm giá vào đơn; lịch sử đơn & đặt lại đơn cũ (cả backend và giao diện) | Tích điểm & hạng thành viên (6.15); đánh giá đơn hàng | `dev/hoang` |
| **3. Đạt** | Bếp, phục vụ, thông báo và triển khai | Gọi món và gọi thêm món tại bàn, ghi chú món; màn hình bếp (KDS), hàng đợi ưu tiên giờ lấy, trạng thái món, báo hết món; giao diện phục vụ, mang món, báo sai/thiếu món; đóng gói đơn online, mã lấy món, bàn giao; thông báo thời gian thực (6.8); môi trường Docker Compose cho cả nhóm, triển khai bản demo HTTPS, hướng dẫn cài đặt | — | `dev/dat` |
| **4. Tuấn** | Hóa đơn, thanh toán, ca làm và báo cáo tài chính | Tính tổng tiền, gộp lượt gọi, tiền mặt, VietQR (6.4), chống thanh toán trùng bằng `Idempotency-Key` (6.10), khoản chuyển thiếu, chờ hoàn tiền, hoàn tiền, tiền thu hộ (COD) & đối soát, mở ca, chốt ca, đối chiếu tiền thực tế, trang thanh toán QR cho khách; báo cáo tài chính (doanh thu theo ngày, ca, loại đơn; hoàn tiền; tiền thu hộ chờ đối soát — 6.7) | Xuất báo cáo ra Excel (Apache POI) | `dev/tuan` |
| **5. Mạnh** | Kho, mã giảm giá, báo cáo vận hành và gợi ý món | Nguyên liệu, công thức món, nhập kho, trừ kho khi bếp bắt đầu làm món (6.6), cảnh báo tồn thấp, lịch sử nhập/xuất kho, mã giảm giá (6.5), báo cáo vận hành (món bán chạy, đơn bị hủy, thời gian chuẩn bị trung bình, tồn thấp — 6.7), giao diện quản trị kho, gợi ý món đi kèm (tính dữ liệu 90 ngày và API — 6.12) | Theo dõi hao hụt; dự báo nguyên liệu (6.16) | `dev/manh` |
| **6. Trang** | Giao hàng, GPS và ETA | Khu vực giao, phí giao, phân công người giao kèm gợi ý 3 người gần nhất (6.13), giao diện người giao trên điện thoại, nhận GPS, API theo dõi giao hàng, cảnh báo dữ liệu cũ sau 45 giây, ETA (Haversine), chế độ ngoại tuyến 500 điểm GPS (6.14), thu hộ & giao thất bại phía người giao | — | `dev/trang` |
| **7. Bình** | Giao diện khách hàng và chatbox | Trang thông tin, bản đồ Leaflet và giờ mở cửa; thực đơn, giỏ hàng; đặt món tại bàn, đến lấy, giao tận nơi; trang đặt bàn (6.2); chatbox tìm món (giao diện & phân tích câu hỏi — 6.1); hiển thị gợi ý món đi kèm (6.12); trang theo dõi đơn, bản đồ người giao và ETA | Chatbox nhớ ngữ cảnh 5 lượt; giao diện điểm tích lũy (6.15) | `dev/binh` |

---

## 8. Kế hoạch làm việc chi tiết 4 tuần (09/12/2026 – 05/01/2027)

### 8.1 Lịch làm việc & Mốc cuối tuần (T2–T6, bỏ T7 & CN)

| Tuần | Ngày làm việc | Mốc bắt buộc đạt cuối tuần |
| --- | --- | --- |
| **Tuần 1** | T4 09/12, T5 10/12, T6 11/12, T2 14/12, T3 15/12 | Database 33 bảng & dữ liệu mẫu chạy được; Swagger chốt; đăng nhập 7 cổng vai trò + ADMIN tạo nhân viên; CRUD thực đơn, bàn, kho; khung giao diện các vai trò |
| **Tuần 2** | T4 16/12, T5 17/12, T6 18/12, T2 21/12, T3 22/12 | Luồng **ăn tại bàn** chạy trọn vẹn từ mở bàn → đóng bàn; trừ kho; thông báo polling 5s; khung giao hàng & GPS cơ bản |
| **Tuần 3** | T4 23/12, T5 24/12, T6 25/12, T2 28/12, T3 29/12 | Luồng **đến lấy** và **giao hàng** chạy trọn vẹn; VietQR; theo dõi GPS, ETA, ngoại tuyến; các mục Nên làm hoàn thành; **chốt tính năng hết ngày 29/12** |
| **Tuần 4** | T4 30/12, T5 31/12, T2 04/01, T3 05/01 *(01/01 nghỉ lễ)* | Kiểm thử, sửa lỗi, triển khai HTTPS, tài liệu, quay video; **demo chính thức & bàn giao ngày 05/01/2027** |

### 8.2 Quy tắc phối hợp nhóm
- Không tính việc vào Thứ Bảy và Chủ Nhật.
- **Họp đứng 15 phút đầu mỗi ngày**: hôm qua xong gì, hôm nay làm gì, đang vướng ở đâu.
- **Họp cuối tuần** vào các ngày **15/12, 22/12, 29/12**: demo nội bộ bản chạy được trên nhánh `develop` và chốt việc tuần kế tiếp.
- Mỗi thành viên đẩy code lên nhánh riêng hàng ngày và mở PR gộp vào `develop` thường xuyên; mọi thay đổi API phải cập nhật Swagger (`docs/api/openapi.json`) và báo nhóm trong buổi họp sáng.
- Chỉ làm mục **Làm nếu kịp** khi phần bắt buộc của bản thân đã chạy ổn định.

### 8.3 Các mốc phụ thuộc chéo giữa thành viên

| Hạn chót | Đầu ra cần bàn giao | Người bàn giao → Người nhận |
| --- | --- | --- |
| Hết **10/12** | Schema Flyway 33 bảng + dữ liệu mẫu chạy được; môi trường Docker Compose sẵn sàng | **Thiện** (gộp schema) & **Đạt** (Docker Compose) → Cả nhóm *(đã có sẵn ở base)* |
| Hết **11/12** | Bản đăng nhập 7 vai trò & hợp đồng API Swagger chốt | **Thiện** & Cả nhóm → Frontend/Backend làm song song |
| Hết **15/12** | API xem & tìm thực đơn hoàn chỉnh | **Hoàng** → **Bình** (trang thực đơn & chatbox) *(đã có sẵn ở base)* |
| Hết **22/12** | Cơ chế `Idempotency-Key` dùng chung; sự kiện bếp bắt đầu nấu | **Hoàng** → **Tuấn** (áp cho VietQR); **Đạt** → **Mạnh** (trừ kho) |
| Hết **26/12** | API theo dõi giao hàng & ETA (`GET /api/orders/{id}/tracking`) | **Trang** → **Bình** (dựng bản đồ theo dõi khách) |
| Hết **29/12** | API gợi ý món đi kèm; sự kiện thanh toán xong | **Mạnh** → **Bình** (hiển thị gợi ý); **Tuấn** → **Hoàng** (tích điểm nếu làm) |

---

### 8.4 Tuần 1 (Thứ Tư 09/12 – Thứ Ba 15/12): Thiết kế, khởi tạo và nền tảng

- **Cả nhóm**:
  - **09/12**: Họp khởi động, chốt nghiệp vụ, mức ưu tiên mục 6, quy tắc Git/PR (mục 13) và chuẩn lỗi `ProblemDetail`/phân trang.
  - **09–10/12**: Rà soát 33 bảng Flyway (`V1`–`V9`) + seed `V1000` + `DevDataSeeder` 7 vai trò (**Thiện** chủ trì chốt).
  - **10–11/12**: Chốt hợp đồng API trên Swagger (`/v3/api-docs`) để frontend & backend làm song song.
  - **15/12**: Họp cuối tuần & demo nội bộ: đăng nhập 7 vai trò qua 7 cổng riêng, `ADMIN` tạo nhân viên, xem thực đơn, xem sơ đồ bàn.

| Thành viên | Kế hoạch chi tiết theo ngày (Tuần 1) |
| --- | --- |
| **1. Thiện** (`dev/thien`) | **09/12**: Kiểm tra khung Spring Boot, MySQL Docker, cấu trúc chung (`ProblemDetail`, `ErrorCode`, `Clock`).<br>**10–11/12**: Hoàn thiện Spring Security, 7 cổng đăng nhập (`expectedRole`), đăng ký `CUSTOMER`, JWT & refresh token (hạn phát hành: hết 11/12).<br>**14/12**: Phân quyền 7 vai trò trên endpoint; API quản lý tài khoản nhân viên (`POST/GET /api/admin/users`) & gán/thu hồi vai trò.<br>**15/12**: CRUD bàn, sơ đồ bàn, khung layout bảo vệ route theo vai trò cho cả nhóm dùng. |
| **2. Hoàng** (`dev/hoang`) | **09–10/12**: Rà soát bảng `menu_categories`, `menu_items`, `restaurant_info`, `orders`, `order_items`, `order_status_history`, `pickup_slots`, `idempotency_keys`; chốt cách lưu snapshot `unit_price`.<br>**11–14/12**: CRUD nhóm món & món ăn (giá, ảnh, trạng thái còn bán) kèm giao diện quản trị thực đơn.<br>**14–15/12**: Hoàn thiện API xem/lọc thực đơn (tên không dấu, nhóm, giá, còn bán) cho **Bình** & chatbox; dựng khung API tạo đơn. |
| **3. Đạt** (`dev/dat`) | **09–10/12**: Hoàn thiện môi trường Docker Compose (MySQL, backend, frontend) và hướng dẫn chạy chung cho cả nhóm.<br>**11/12**: Rà soát `kitchen_tickets`, chốt máy trạng thái món (`PENDING`/`COOKING`/`READY`/`SERVED`/`CANCELLED`) và thiết kế màn hình bếp & phục vụ.<br>**14–15/12**: Dựng khung giao diện bếp & phục vụ bằng dữ liệu giả theo Swagger; kiểm tra gửi/nhận thử WebSocket STOMP `/topic/kitchen`. |
| **4. Tuấn** (`dev/tuan`) | **09–10/12**: Rà soát `invoices`, `payments`, `refunds`, `shifts`; chốt quy tắc chống trùng khi tạo QR và công thức tính tổng tiền (`subtotal - discount + delivery_fee`).<br>**11–14/12**: API tạo hóa đơn, tính tổng tiền, khung thanh toán tiền mặt và mở ca.<br>**15/12**: Khung giao diện thu ngân (danh sách hóa đơn chờ thanh toán). |
| **5. Mạnh** (`dev/manh`) | **09–10/12**: Rà soát `ingredients`, `recipes`, `stock_movements`, `vouchers`, `voucher_usages`; chốt định lượng mẫu cho các món chính.<br>**11–14/12**: CRUD nguyên liệu, nhập kho, khai báo định lượng món kèm giao diện quản trị kho.<br>**15/12**: Dữ liệu mẫu nguyên liệu & công thức; dựng khung API mã giảm giá. |
| **6. Trang** (`dev/trang`) | **09–10/12**: Rà soát `delivery_zones`, `deliveries`, `delivery_locations`; chốt công thức ETA Haversine & thiết kế hàng đợi GPS ngoại tuyến.<br>**11–14/12**: CRUD khu vực giao & phí giao; API khung `deliveries`; thử lấy tọa độ Geolocation API trên điện thoại thật.<br>**15/12**: Dựng khung app người giao hàng (danh sách đơn được phân công, nút mở chỉ đường). |
| **7. Bình** (`dev/binh`) | **09–10/12**: Phác thảo giao diện khách hàng; thống nhất `MapView` bọc Leaflet; chốt luật phân tích câu hỏi tiếng Việt cho chatbox.<br>**11–14/12**: Hoàn thiện khung React (route khách, layout, trang thông tin nhà hàng + bản đồ Leaflet + giờ mở cửa).<br>**15/12**: Trang thực đơn (danh sách, lọc nhóm, tìm không dấu, lọc giá, phân trang) nối API thật của **Hoàng**. |

---

### 8.5 Tuần 2 (Thứ Tư 16/12 – Thứ Ba 22/12): Hoàn thành luồng ăn tại bàn

- **Mục tiêu cuối tuần (hết 22/12)**: Luồng `Mở bàn → Gọi món → Gửi bếp → Món sẵn sàng → Mang món → Thanh toán → Đóng bàn` chạy trọn vẹn trên môi trường chung.

| Thành viên | Kế hoạch chi tiết theo ngày (Tuần 2) |
| --- | --- |
| **1. Thiện** (`dev/thien`) | **16–17/12**: API mở & đóng lượt phục vụ (`dining_sessions`), cấp mã lượt; giao diện lễ tân (bàn trống / đang phục vụ).<br>**18/12**: Kiểm thử phân quyền toàn bộ API hiện có; thiết kế cơ chế ghi `audit_logs` dùng chung.<br>**21–22/12**: Ghi nhật ký khi đổi vai trò & đổi giá; màn hình lễ tân xem các đơn đang xử lý. |
| **2. Hoàng** (`dev/hoang`) | **16–17/12**: Giỏ hàng & API tạo đơn tại bàn (`DINE_IN`, lưu `unit_price` lúc đặt), trạng thái đơn & `order_status_history`.<br>**18/12**: API lịch sử đơn của khách hàng & đặt lại đơn cũ.<br>**21–22/12**: Xây dựng cơ chế `Idempotency-Key` dùng chung (lưu `idempotency_keys`, hết hạn 24 giờ) áp dụng cho `POST /api/orders` để **Tuấn** dùng lại; giao diện lịch sử đơn & đặt lại. |
| **3. Đạt** (`dev/dat`) | **16–17/12**: Gọi món và gọi thêm món tại bàn, ghi chú món, gửi món xuống bếp.<br>**18–21/12**: Màn hình bếp KDS (hàng đợi, chuyển trạng thái `COOKING`/`READY`, báo món hết); phát sự kiện bắt đầu nấu để **Mạnh** trừ kho.<br>**21–22/12**: Giao diện phục vụ (xem món `READY`, xác nhận `SERVED`, báo sai/thiếu món); thông báo bằng polling 5 giây. |
| **4. Tuấn** (`dev/tuan`) | **16–17/12**: API hóa đơn, gộp nhiều lượt gọi tại bàn vào 1 hóa đơn, thanh toán tiền mặt.<br>**18/12**: Đóng bàn sau thanh toán (gọi API đóng lượt của **Thiện**); giao diện thu ngân.<br>**21–22/12**: Mở ca, chốt ca, đối chiếu tiền thực tế với hệ thống; viết unit test tính tiền & đối soát. |
| **5. Mạnh** (`dev/manh`) | **16–17/12**: Trừ kho tự động theo định lượng khi nhận sự kiện bếp bắt đầu nấu từ **Đạt**; cảnh báo tồn thấp; lịch sử nhập/xuất kho.<br>**18–21/12**: Mã giảm giá (6.5: phần trăm/số tiền, hạn dùng, giá trị tối thiểu, lượt tối đa), API kiểm tra điều kiện backend + giao diện quản trị mã.<br>**22/12**: Cùng cả nhóm test luồng ăn tại bàn end-to-end, đối chiếu tồn kho sau mỗi món. |
| **6. Trang** (`dev/trang`) | **16–17/12**: API tính phí giao theo khu vực; API đổi trạng thái giao hàng (nhận đơn, bắt đầu giao, đã giao, giao thất bại).<br>**18–21/12**: Giao diện người giao (danh sách đơn, địa chỉ, SĐT khách, mở chỉ đường); API `POST /api/deliveries/{id}/location` lưu `accuracy`, `recordedAt`, `receivedAt`.<br>**22/12**: Hoàn thiện công thức ETA Haversine & API gợi ý 3 người giao rảnh gần quán nhất (test dữ liệu mẫu). |
| **7. Bình** (`dev/binh`) | **16–17/12**: Giỏ hàng, ghi chú món, chọn hình thức phục vụ; hoàn thiện giao diện đăng ký & đăng nhập khách hàng.<br>**18–21/12**: Trang gọi món tại bàn bằng mã lượt phục vụ; giao diện chatbox và API tìm món (`KeywordProductSearchParser` nối MySQL).<br>**22/12**: Kiểm thử giao diện khách trên điện thoại; sửa lỗi sau buổi demo nội bộ. |

---

### 8.6 Tuần 3 (Thứ Tư 23/12 – Thứ Ba 29/12): Đặt món online, giao hàng & tính năng nâng cao

- **Luồng đến lấy**: `Đặt đến lấy → Xác nhận → Chuẩn bị → Đóng gói → Nhận món (mã lấy)`
- **Luồng giao tận nơi**: `Đặt giao hàng → Phân công → Bật GPS → Theo dõi vị trí & ETA → Giao thành công`
- **Chốt tính năng (Feature Freeze)**: hết ngày **29/12/2026**. Sau ngày này chỉ sửa lỗi.

| Thành viên | Kế hoạch chi tiết theo ngày (Tuần 3) |
| --- | --- |
| **1. Thiện** (`dev/thien`) | **23–24/12**: Đặt bàn trước (6.2): API kiểm tra bàn phù hợp, khóa chống trùng bàn & giờ, lễ tân xác nhận/từ chối + giao diện lễ tân.<br>**25–28/12**: Nhật ký thao tác (6.11) cho hoàn tiền, xác nhận thanh toán, phân công người giao, chốt ca; giao diện xem & lọc nhật ký cho `ADMIN`.<br>**28–29/12**: Mở rộng giới hạn gọi API (login, chatbox); hoàn thiện bảo mật kênh WebSocket cùng **Đạt**. |
| **2. Hoàng** (`dev/hoang`) | **23–24/12**: Đơn đến lấy (chọn giờ lấy, `pickup_slots`, giới hạn suất & khóa suất cuối khi 2 khách đặt cùng lúc — 6.3); đơn giao (địa chỉ, khu vực, phí giao).<br>**25–28/12**: Lễ tân xác nhận/hủy đơn online (kèm giao diện); áp mã giảm giá vào đơn (gọi API của **Mạnh**).<br>**29/12**: Chốt & sửa lỗi đơn hàng. *Nếu kịp*: tích điểm & hạng thành viên (6.15) khi nhận sự kiện thanh toán xong từ **Tuấn**. |
| **3. Đạt** (`dev/dat`) | **23–24/12**: Đóng gói đơn online, sinh & kiểm tra mã lấy món, bàn giao đơn cho người giao; màn hình bếp lọc theo loại đơn & ưu tiên theo giờ lấy.<br>**25–28/12**: Nâng thông báo lên WebSocket STOMP (6.8): phiếu món mới cho bếp, món `READY` cho phục vụ, đơn online/đặt bàn mới cho lễ tân, trạng thái đơn cho khách; tự kết nối lại và fallback polling 5s.<br>**29/12**: Triển khai bản thử lên máy chủ HTTPS (Docker Compose) để cả nhóm kiểm thử. |
| **4. Tuấn** (`dev/tuan`) | **23–24/12**: VietQR (6.4): tạo QR theo số tiền & mã hóa đơn, áp `Idempotency-Key` cho `POST /api/invoices/{id}/payments/qr`; trang thanh toán QR cho khách.<br>**25–28/12**: Thu ngân xác nhận thanh toán, xử lý chuyển thiếu, chờ hoàn tiền, hoàn tiền, đối soát tiền thu hộ (COD); phát sự kiện thanh toán xong.<br>**29/12**: Báo cáo tài chính (6.7): doanh thu theo ngày, ca, loại đơn; hoàn tiền; COD chờ đối soát (`GET /api/reports/revenue`). |
| **5. Mạnh** (`dev/manh`) | **23–24/12**: Phối hợp **Hoàng** áp mã giảm giá vào đơn; trừ kho cho đơn đến lấy và đơn giao.<br>**25–26/12**: Báo cáo vận hành (6.7): món bán chạy (`top-selling-items`), đơn bị hủy, thời gian chuẩn bị trung bình, nguyên liệu tồn thấp (`inventory`) kèm giao diện quản trị.<br>**28–29/12**: Gợi ý món đi kèm (6.12): tính cặp món từ lịch sử 90 ngày, lưu sẵn, API `GET /api/menu-items/{id}/pairings` + lệnh chạy thủ công cho demo. *Nếu kịp*: theo dõi hao hụt. |
| **6. Trang** (`dev/trang`) | **23–24/12**: Phân công người giao (API & giao diện lễ tân), gợi ý 3 người gần nhất, đổi người giao; ghi nhận tiền thu hộ & giao thất bại phía người giao.<br>**25–26/12**: Theo dõi GPS hoàn chỉnh: chỉ ghi khi đang giao, dừng khi đã giao/thất bại; API `GET /api/orders/{id}/tracking` kèm ETA & cảnh báo dữ liệu cũ quá 45 giây.<br>**28–29/12**: Chế độ ngoại tuyến (6.14): lưu tối đa ~500 điểm GPS, gửi lại theo `recordedAt`, xếp hàng trạng thái giao cùng GPS và chỉ hiển thị khách sau khi server xác nhận. |
| **7. Bình** (`dev/binh`) | **23–24/12**: Trang đặt món đến lấy (chọn khung giờ còn chỗ, hiển thị mã lấy món) & trang đặt giao hàng (địa chỉ, khu vực, phí giao); áp mã giảm giá.<br>**25–26/12**: Trang đặt bàn trước; trang theo dõi đơn (trạng thái tự cập nhật).<br>**28–29/12**: Bản đồ vị trí người giao, ETA, cảnh báo dữ liệu cũ > 45 giây; hiển thị gợi ý món đi kèm; hoàn thiện chatbox (bấm kết quả thêm vào giỏ). *Nếu kịp*: chatbox nhớ 5 lượt ngữ cảnh, giao diện điểm tích lũy. |

---

### 8.7 Tuần 4 (Thứ Tư 30/12 – Thứ Ba 05/01): Tích hợp, kiểm thử, triển khai và demo

- **Cả nhóm**:
  - **30/12**: Không thêm tính năng mới. Kiểm thử toàn bộ 3 luồng trên bản HTTPS, ghi log lỗi & sửa lỗi ưu tiên cao.
  - **31/12**: Kiểm tra phân quyền 7 vai trò, đơn gửi trùng, thanh toán trùng, 2 khách đặt suất cuối, mất mạng khi giao hàng; chạy thử kịch bản demo lần 1; chốt danh sách tính năng nâng cao hoàn thành.
  - **01/01/2027**: Nghỉ lễ Tết Dương lịch *(chỉ dùng làm ngày dự phòng nếu cả nhóm thống nhất)*.
  - **04/01/2027**: Chạy thử kịch bản demo lần 2 trên bản cuối, đóng băng mã nguồn; hoàn thiện tài liệu (API, cài đặt, báo cáo kiểm thử, mô tả phần việc cá nhân); quay video 3 luồng đặt món.
  - **05/01/2027**: **Demo chính thức và bàn giao đủ 12 sản phẩm**.

| Thành viên | Kế hoạch chi tiết theo ngày (Tuần 4) |
| --- | --- |
| **1. Thiện** | **30–31/12**: Kiểm thử quyền toàn bộ endpoint theo bảng vai trò & API, kiểm thử rate limit; hoàn thiện nhật ký thao tác.<br>**04/01**: Chốt tài khoản demo 7 vai trò; viết mô tả phần việc cá nhân. |
| **2. Hoàng** | **30–31/12**: Kiểm thử giỏ hàng, giá snapshot, mã giảm, hết món, 2 khách đặt suất cuối cùng lúc; unit test tạo đơn & `Idempotency-Key`. *Nếu kịp*: tích điểm (30/12).<br>**04/01**: Viết mô tả phần việc cá nhân & báo cáo kiểm thử. |
| **3. Đạt** | **30–31/12**: Kiểm thử bếp, đóng gói, bàn giao, thông báo realtime (ngắt kết nối rồi nối lại & fallback polling).<br>**04/01**: Triển khai bản cuối lên HTTPS; hoàn thiện hướng dẫn cài đặt. |
| **4. Tuấn** | **30–31/12**: Kiểm thử QR, thanh toán thiếu/sai, chống trùng, hoàn tiền, chốt ca. *Nếu kịp*: xuất Excel Apache POI.<br>**04/01**: Viết mô tả phần việc cá nhân & báo cáo kiểm thử. |
| **5. Mạnh** | **30–31/12**: Đối chiếu tồn kho với báo cáo; unit test trừ kho. *Nếu kịp*: dự báo nguyên liệu (6.16).<br>**04/01**: Chuẩn bị đơn lịch sử trong dữ liệu mẫu để demo gợi ý món đi kèm có kết quả rõ. |
| **6. Trang** | **30–31/12**: Kiểm thử GPS, ETA và mất mạng khi giao bằng điện thoại thật (đi thử ngoài thực tế); hoàn thiện chế độ ngoại tuyến.<br>**04/01**: Hoàn thiện tài liệu API giao hàng & mô tả phần việc cá nhân. |
| **7. Bình** | **30–31/12**: Kiểm thử giao diện khách trên điện thoại, chatbox và bản đồ.<br>**04/01**: Chuẩn bị dữ liệu & tài khoản demo; soạn kịch bản và quay video giới thiệu 3 luồng. |

> **Thứ tự cắt giảm bắt buộc nếu trễ tiến độ** (tuyệt đối không cắt thời gian kiểm thử):
> `Các mục Làm nếu kịp (6.15, 6.16, xuất Excel, hao hụt, đánh giá, chatbox nhớ ngữ cảnh)` → `6.12 (gợi ý món)` → `6.13 (bỏ gợi ý người giao, giữ ETA)` → `6.8 (dùng polling 5 giây)` → `6.11 (nhật ký thao tác)` → `6.2 (đặt bàn trước)`.

---

## 9. Các bảng MySQL chính (33 bảng trong Base Project)

Base project hiện tại đã cài sẵn **33 bảng** qua Flyway `V1`–`V9` (31 bảng từ tài liệu v2/v3 + 2 bảng bổ sung `refresh_tokens`, `restaurant_info` phục vụ thu hồi refresh token và cấu hình bản đồ/giờ mở cửa nhà hàng):

| Nhóm | Các bảng | Người phụ trách |
| --- | --- | --- |
| Tài khoản & phân quyền (`V1`) | `users`, `roles`, `user_roles`, `refresh_tokens` *(bổ sung)* | **Thiện** |
| Bàn & đặt chỗ (`V2`) | `restaurant_tables`, `dining_sessions`, `reservations` | **Thiện** |
| Thực đơn & thông tin quán (`V3`) | `menu_categories`, `menu_items`, `restaurant_info` *(bổ sung)* | **Hoàng** |
| Đơn hàng & bếp (`V4`) | `pickup_slots`, `orders`, `order_items`, `order_status_history`, `kitchen_tickets` | **Hoàng** (`order`) · **Đạt** (`kitchen`) |
| Thanh toán & ca làm (`V5`) | `shifts`, `invoices`, `payments`, `refunds` | **Tuấn** |
| Kho & công thức (`V6`) | `ingredients`, `recipes`, `stock_movements` | **Mạnh** |
| Giao hàng (`V7`) | `delivery_zones`, `deliveries`, `delivery_locations` | **Trang** |
| Khuyến mãi & phản hồi (`V8`) | `vouchers`, `voucher_usages`, `reviews`, `notifications` | **Mạnh** (`promotion`) · **Hoàng** (`review`) · **Đạt** (`notification`) |
| Nâng cao (`V9`) | `audit_logs`, `idempotency_keys`, `loyalty_accounts`, `loyalty_transactions` | **Thiện** (`audit`) · **Hoàng** (`idempotency`, `loyalty`) |

---

## 10. Danh sách API quan trọng

| Nhóm | Phương thức | Endpoint | Trạng thái ở Base | Phụ trách |
| --- | --- | --- | --- | --- |
| Xác thực & Tài khoản | `POST` | `/api/auth/login` *(hỗ trợ `expectedRole` theo từng cổng vai trò)* | Đã có | **Thiện** |
| Xác thực & Tài khoản | `POST` | `/api/auth/register` *(chỉ cấp quyền `CUSTOMER`)* | Đã có | **Thiện** |
| Xác thực & Tài khoản | `POST` | `/api/auth/refresh`, `/api/auth/logout`, `GET /api/auth/me` | Đã có | **Thiện** |
| Quản trị tài khoản | `GET`, `POST` | `/api/admin/users` *(chỉ `ADMIN`, tạo 6 vai trò nhân viên)* | Đã có | **Thiện** |
| Thực đơn & Thông tin quán | `GET` | `/api/menu-categories`, `/api/menu-items`, `/api/restaurant-info` | Đã có | **Hoàng** |
| Bàn & Lượt phục vụ | `GET` | `/api/restaurant-tables` (`ADMIN`, `RECEPTIONIST`) | Đã có | **Thiện** |
| Bàn & Lượt phục vụ | `POST`, `PATCH` | `/api/table-sessions`, `/api/table-sessions/{id}/close` | Chưa làm | **Thiện** |
| Đặt bàn | `POST`, `PATCH` | `/api/reservations`, `/api/reservations/{id}/confirm` | Chưa làm | **Thiện** |
| Đơn hàng | `POST`, `GET`, `PATCH` | `/api/orders` *(kèm `Idempotency-Key`)*, `/api/orders/{id}`, `/confirm`, `/cancel` | Chưa làm | **Hoàng** |
| Bếp | `GET`, `PATCH` | `/api/kitchen/tickets`, `/api/kitchen/items/{id}/status` | Chưa làm | **Đạt** |
| Thanh toán | `POST` | `/api/invoices/{id}/payments/qr` *(kèm `Idempotency-Key`)*, `/confirm`, `/refund` | Chưa làm | **Tuấn** |
| Giao hàng | `POST`, `PATCH`, `GET` | `/api/deliveries/{id}/assign`, `/status`, `/location`, `/api/orders/{id}/tracking` | Chưa làm | **Trang** |
| Báo cáo | `GET` | `/api/reports/revenue` (**Tuấn**), `/top-selling-items` & `/inventory` (**Mạnh**) | Chưa làm | **Tuấn**, **Mạnh** |
| Nâng cao | `GET` | `/api/menu-items/{id}/pairings` (**Mạnh**), `/api/deliveries/{id}/suggested-drivers` (**Trang**), `/api/reports/ingredient-forecast` (**Mạnh**), `/api/loyalty/me` (**Hoàng**), `/api/audit-logs` (**Thiện**) | Chưa làm | Theo module |
| Thời gian thực | `WS` | `/ws` (STOMP: `/topic/kitchen`, `/topic/orders/{id}`) | Khung + JWT đã có | **Đạt**, **Thiện** |

---

## 11. Kịch bản demo cuối dự án (Thứ Ba 05/01/2027)

Chạy thử kịch bản vào **31/12** và **04/01** trên bản HTTPS *(các bước 3, 10, 12, 16 thuộc nhóm Nên làm; nếu mục tương ứng bị cắt thì bỏ bước đó)*:

1. Khách truy cập website, tự đăng ký ở `/register` hoặc đăng nhập ở `/login`.
2. Khách xem thông tin và bản đồ nhà hàng.
3. Khách dùng chatbox tìm món, thêm món gợi ý đi kèm vào giỏ.
4. Khách đặt món đến lấy, bấm xác nhận 2 lần và hệ thống chỉ tạo đúng 1 đơn (`Idempotency-Key`).
5. Khách thanh toán VietQR.
6. Lễ tân đăng nhập ở `/reception/login`, nhận thông báo và xác nhận đơn.
7. Đầu bếp đăng nhập ở `/kitchen/login`, nhận phiếu món ngay lập tức.
8. Phục vụ đăng nhập ở `/waiter/login`, đóng gói và khách nhận món bằng mã lấy.
9. Một khách khác đặt món giao tận nơi.
10. Lễ tân phân công người giao gần nhất theo gợi ý.
11. Nhân viên giao hàng đăng nhập ở `/driver/login`, bật GPS, tạm mất mạng rồi có lại và dữ liệu vẫn được gửi đủ theo `recordedAt`.
12. Khách xem vị trí gần nhất và ETA trên bản đồ Leaflet.
13. Nhân viên giao hàng xác nhận đã giao và ghi tiền thu hộ (COD).
14. Thu ngân đăng nhập ở `/cashier/login`, đối soát tiền thu hộ và chốt ca.
15. Quản trị đăng nhập ở `/admin/login`, xem doanh thu theo từng loại đơn.
16. Quản trị xem nhật ký thao tác của lần hoàn tiền (và demo tạo tài khoản nhân viên mới ở `/admin/users`).

---

## 12. Danh sách 12 sản phẩm cần bàn giao (Hạn: hết Thứ Ba 05/01/2027)

| STT | Sản phẩm | Ghi chú |
| --- | --- | --- |
| 1 | Source code React (`frontend/`) | Pass `npm run lint`, `npm run test`, `npm run build` |
| 2 | Source code Spring Boot (`backend/`) | Pass `./mvnw verify` (Testcontainers + ArchUnit) |
| 3 | File tạo database MySQL (`V1`–`V9` + `docker-compose.yml`) | Chạy sạch trên MySQL 8.4 |
| 4 | Tài liệu API (`docs/api/openapi.json` & Swagger UI) | Cập nhật đúng endpoint cuối cùng |
| 5 | Tài khoản demo cho 7 vai trò | `admin`, `reception`, `chef`, `waiter`, `cashier`, `driver`, `customer` |
| 6 | Dữ liệu mẫu (`V1000__dev_reference_data.sql` + dữ liệu demo) | Đủ bàn, món, nguyên liệu, khu vực giao, lịch sử đơn |
| 7 | Link demo HTTPS | **Đạt** phụ trách triển khai |
| 8 | Video giới thiệu 3 luồng đặt món | **Bình** chủ trì soạn kịch bản & quay |
| 9 | Hướng dẫn cài đặt (`README.md`) | Có sẵn cho Windows PowerShell & macOS/Linux bash |
| 10 | Báo cáo kiểm thử | Kết quả unit test, integration test & kịch bản demo |
| 11 | Mô tả phần việc riêng của từng thành viên | Nộp chậm nhất **04/01/2027** |
| 12 | Tài liệu tính năng nâng cao (mức ưu tiên & trạng thái hoàn thành) | Chốt ngày **31/12/2026** |

---

## 13. Quy ước nhánh Git cho 7 thành viên & Lệnh tạo trên GitHub

### 13.1 Cấu trúc nhánh chuẩn
- **`main`**: nhánh phát hành ổn định (chỉ gộp từ `develop` sau khi demo/kiểm thử đạt; bật Branch Protection trên GitHub).
- **`develop`**: nhánh tích hợp chung của cả nhóm (mọi PR gộp vào `develop` bắt buộc pass `./mvnw verify` và `npm run lint && npm run test && npm run build`).
- **7 nhánh làm việc chính của 7 thành viên** (đã tạo sẵn ở local từ `develop` để đẩy lên GitHub `https://github.com/binhptit2810/Restaurant_Management`):
  1. `dev/thien` — **Cao Chí Thiện** (Thành viên 1: `auth`, `user`, `table`, `audit`)
  2. `dev/hoang` — **Vũ Đức Huy Hoàng** (Thành viên 2: `menu`, `order`, `idempotency`, `loyalty`, `review`)
  3. `dev/dat` — **Đỗ Tiến Đạt** (Thành viên 3: `kitchen`, `notification`, Docker/HTTPS)
  4. `dev/tuan` — **Tô Anh Tuấn** (Thành viên 4: `payment`, `report` tài chính)
  5. `dev/manh` — **Đỗ Đức Mạnh** (Thành viên 5: `inventory`, `promotion`, `report` vận hành, gợi ý món)
  6. `dev/trang` — **Trang** (Thành viên 6: `delivery`, GPS, ETA, ngoại tuyến)
  7. `dev/binh` — **Đặng Thanh Bình** *(Trưởng nhóm)* (Thành viên 7: `chatbot`, giao diện khách hàng)
- **Nhánh con cho từng tính năng (khuyên dùng khi làm nhiều đầu việc song song)**:
  - `feat/<ten>/<mo-ta-ngan>` (ví dụ: `feat/thien/reservations`, `feat/hoang/pickup-slots`, `feat/dat/kds-stomp`, `feat/tuan/vietqr`, `feat/manh/inventory-deduction`, `feat/trang/offline-gps`, `feat/binh/chatbot-ui`)
  - `fix/<ten>/<mo-ta-loi>` (ví dụ: `fix/hoang/pickup-slot-lock`)

### 13.2 Quy tắc commit (Conventional Commits)
- `feat(<module>): ...` — thêm tính năng mới
- `fix(<module>): ...` — sửa lỗi
- `test(<module>): ...` — bổ sung kiểm thử
- `docs: ...` — cập nhật tài liệu
- `chore: ...` — cấu hình, hạ tầng, công cụ

### 13.3 Lệnh đẩy đủ 9 nhánh (`main`, `develop` + 7 nhánh thành viên) lên GitHub

Remote `origin` đã được gắn tới `https://github.com/binhptit2810/Restaurant_Management.git` và 7 nhánh `dev/*` đã tạo sẵn ở local. Chỉ cần chạy:

```powershell
# Đẩy toàn bộ 9 nhánh (main, develop và 7 nhánh dev/*) lên GitHub
git push --all origin
```

Hoặc đẩy từng nhánh cụ thể (nếu dùng trên máy mới chưa có nhánh `dev/*`):

```powershell
git push -u origin main
git push -u origin develop

$branches = @("dev/thien", "dev/hoang", "dev/dat", "dev/tuan", "dev/manh", "dev/trang", "dev/binh")
foreach ($b in $branches) {
    git branch -f $b develop
    git push -u origin $b
}
```

*(Trên macOS/Linux bash)*:
```bash
git push --all origin
```
