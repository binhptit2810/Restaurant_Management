# Kiến trúc hệ thống — RestaurantHub

## 1. Tổng quan kiến trúc

RestaurantHub được tổ chức theo mô hình **Modular Monolith** cho backend (Spring Boot 3.5 + Java 21) và **SPA** cho frontend (React 19 + Vite + TypeScript), kết nối với **MySQL 8.4** chạy trong Docker Desktop.

```mermaid
flowchart TB
    subgraph Client["Frontend (React 19 + Vite :5173)"]
        UI["Pages theo 7 vai trò"]
        AUTH_FE["AuthProvider (Access Token trong RAM)"]
        AXIOS["Axios + Refresh Interceptor"]
        STOMP_FE["RealtimeStompClient (@stomp/stompjs)"]
        MAP["MapView (Leaflet / OSM)"]
    end

    subgraph Backend["Backend Modular Monolith (Spring Boot 3.5 :8080)"]
        SEC["Spring Security + JWT Filter + RateLimiter"]
        WS["STOMP WebSocket (/ws + JWT CONNECT)"]
        COMMON["common/* (error, persistence, time, config, web)"]

        subgraph CoreModules["17 Business Modules (vn.restauranthub.modules.*)"]
            M_AUTH["auth"]
            M_USER["user"]
            M_TABLE["table"]
            M_MENU["menu"]
            M_ORDER["order"]
            M_KITCHEN["kitchen"]
            M_PAYMENT["payment"]
            M_INV["inventory"]
            M_PROMO["promotion"]
            M_REPORT["report"]
            M_DELIV["delivery"]
            M_LOYAL["loyalty"]
            M_REV["review"]
            M_NOTIF["notification"]
            M_AUDIT["audit"]
            M_IDEM["idempotency"]
            M_CHAT["chatbot"]
        end
    end

    DB[("MySQL 8.4 (Docker :3307)\n33 bảng · utf8mb4 · UTC")]

    UI --> AXIOS
    UI --> STOMP_FE
    UI --> MAP
    AUTH_FE <--> AXIOS
    AXIOS -->|"Vite Proxy /api"| SEC
    STOMP_FE -->|"Vite Proxy /ws"| WS
    SEC --> CoreModules
    WS --> M_KITCHEN
    WS --> M_NOTIF
    CoreModules --> COMMON
    CoreModules --> DB
```

## 2. Cấu trúc chuẩn của một Module & Luật ArchUnit

Mỗi trong 17 module thuộc `vn.restauranthub.modules.<module>` gồm:
- `package-info.java`: mô tả trách nhiệm, bảng sở hữu, thành viên phụ trách.
- `api/`: REST controller, request/response Java `record`, và facade công khai để module khác gọi.
- `service/`: use case nghiệp vụ gắn `@Transactional` (`readOnly = true` cho thao tác đọc).
- `domain/`: JPA entity, enum, value object thuộc quyền sở hữu duy nhất của module.
- `repository/`: Spring Data JPA repository nội bộ của module.
- `event/`: domain event `record` phát ra khi cần phối hợp lỏng giữa các module.

Các luật kiến trúc được kiểm tra tự động trong `ArchitectureTest`:
1. Module A **không được import** `domain`, `repository` hoặc `service` của Module B (chỉ dùng `api` hoặc `event`).
2. Controller **không gọi trực tiếp repository** và **không trả về JPA `@Entity`** ra ngoài (kể cả bọc trong `ResponseEntity`, `List`, `Page`).
3. Package `common` **không phụ thuộc** vào bất kỳ module nào trong `modules.*`.
4. Cấm `@Autowired` trên field (bắt buộc constructor injection).

## 3. Luồng xử lý Request & Xác thực

```mermaid
sequenceDiagram
    participant FE as React App (AuthProvider)
    participant Proxy as Vite Proxy (:5173)
    participant Sec as JwtAuthenticationFilter
    participant Ctrl as Module Controller
    participant Svc as Module Service (@Transactional)
    participant DB as MySQL 8.4 (:3307)

    FE->>Proxy: GET /api/restaurant-tables (Bearer accessToken)
    Proxy->>Sec: Chuyển tiếp cùng origin
    Sec->>Sec: Xác thực JWT HS256 (sub, uid, roles, exp)
    alt Access token hết hạn (401)
        Sec-->>FE: 401 ProblemDetail (errorCode=TOKEN_EXPIRED)
        FE->>Proxy: POST /api/auth/refresh (Cookie refresh_token HttpOnly)
        Proxy->>Ctrl: AuthController.refresh()
        Ctrl->>Svc: Kiểm tra SHA-256 trong refresh_tokens & xoay vòng
        Svc->>DB: Thu hồi token cũ, lưu hash token mới
        Ctrl-->>FE: 200 accessToken mới + Set-Cookie mới
        FE->>Proxy: Thử lại request ban đầu (đúng 1 lần)
    end
    Sec->>Ctrl: @PreAuthorize("hasAnyRole('ADMIN','RECEPTIONIST')")
    Ctrl->>Svc: listActiveTables()
    Svc->>DB: SELECT ... FROM restaurant_tables
    DB-->>Ctrl: List<RestaurantTableResponse> (record DTO)
    Ctrl-->>FE: 200 JSON
```

## 4. Luồng Event & Thông báo thời gian thực (WebSocket STOMP)

```mermaid
sequenceDiagram
    participant Client as Bếp / Lễ tân / Khách
    participant WS as /ws (StompJwtChannelInterceptor)
    participant Svc as Kitchen / Order Service
    participant Ch as WebSocketNotificationChannel
    participant Broker as SimpleBroker (/topic, /queue)

    Client->>WS: STOMP CONNECT (Authorization: Bearer <JWT>)
    WS->>WS: Parse & verify JWT → gán Principal
    Client->>Broker: SUBSCRIBE /topic/kitchen
    Svc->>Ch: send(NotificationPayload)
    Ch->>Broker: convertAndSend("/topic/kitchen", payload)
    Broker-->>Client: MESSAGE JSON realtime
```

## 5. Sáu điểm mở rộng (Extension Points)

| Interface | Implementation mặc định | Mục đích | Thay thế sau này |
| --- | --- | --- | --- |
| `payment.provider.QrPaymentProvider` | `MockVietQrPaymentProvider` | Sinh nội dung QR theo mã hóa đơn & số tiền (6.4) | Cổng thanh toán / VietQR thật |
| `delivery.eta.EtaCalculator` | `HaversineEtaCalculator` | Tính quãng đường × 1.3 / 20 km/h (6.13) | Routing API theo đường đi thực |
| `chatbot.intent.ProductSearchParser` | `KeywordProductSearchParser` | Phân tích câu hỏi tiếng Việt tìm món (6.1) | Chatbox ngữ cảnh 5 lượt / LLM |
| `notification.channel.NotificationChannel` | `WebSocketNotificationChannel` | Đẩy thông báo realtime qua STOMP (6.8) | Email, SMS, Zalo |
| `report.export.ReportExporter` | `CsvReportExporter` | Xuất báo cáo CSV UTF-8 (6.7) | Xuất Excel `.xlsx` bằng Apache POI |
| `common.ratelimit.RateLimiter` | `InMemoryRateLimiter` | Giới hạn gọi `/api/auth/login` 5 lần/5 phút (6.9) | Bucket4j / Redis |

## 6. Feature Flags (`app.features`)

Tất cả 17 cờ tính năng được khai báo trong `application.yml` và bind vào `FeatureFlagsProperties`. Chỉ `jwt-rate-limit` bật `true` ở base; 16 tính năng nâng cao mặc định `false` và chỉ bật khi module tương ứng hoàn thiện kèm `@ConditionalOnProperty`.
