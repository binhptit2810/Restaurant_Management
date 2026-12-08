# ADR 0004: Xác thực Stateless JWT + Refresh Token Xoay vòng qua Cookie HttpOnly

- **Trạng thái**: Đã phê duyệt
- **Ngày**: 2026-12-08

## Bối cảnh

Hệ thống có 7 vai trò với các thao tác nhạy cảm (hoàn tiền, chốt ca, đổi giá, phân công giao hàng) và chạy đồng thời trên trình duyệt web lẫn thiết bị di động. Lưu JWT dài hạn trong `localStorage` dễ bị đánh cắp qua XSS và không thể thu hồi ngay khi đăng xuất.

## Quyết định

- **Access token**: JWT HS256 thời hạn ngắn (`15 phút`), chứa `sub`, `uid`, `roles`, `exp`, giữ trong **memory state** của `AuthProvider` trên frontend (không lưu `localStorage`).
- **Refresh token**: Chuỗi ngẫu nhiên `256-bit` gửi qua cookie `HttpOnly; SameSite=Strict; Path=/api/auth` (hạn `7 ngày`). Database chỉ lưu giá trị băm **SHA-256** trong bảng `refresh_tokens`.
- **Rotation & Revocation**: Mỗi lần gọi `POST /api/auth/refresh` sẽ thu hồi token cũ (`revoked_at`, `replaced_by_token_hash`) và cấp token mới; dùng lại token cũ bị từ chối `401`. `POST /api/auth/logout` thu hồi token hiện tại và xóa cookie.
- Bảo vệ `POST /api/auth/login` bằng `RateLimiter` (tối đa 5 lần sai trong 5 phút theo cặp `(username, IP)` → trả `429 RATE_LIMITED`).

## Hệ quả

- **Tích cực**: Giảm thiểu rủi ro XSS đánh cắp token dài hạn, hỗ trợ thu hồi phiên tức thì khi đăng xuất, chống tấn công vét cạn mật khẩu và hoạt động mượt khi dev nhờ Vite proxy cùng origin.
- **Đánh đổi**: Khi triển khai production cần bật HTTPS và thiết lập `app.jwt.cookie-secure=true`; reload trang sẽ thực hiện một lượt gọi `/api/auth/refresh` để khôi phục access token trong bộ nhớ.
