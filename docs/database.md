# Thiết kế cơ sở dữ liệu — RestaurantHub (33 bảng)

## 1. Quy tắc schema chung

- **Hệ quản trị**: MySQL 8.4 (Docker Desktop, host port `3307`, container port `3306`).
- **Charset / Collation / Timezone**: `ENGINE=InnoDB`, `utf8mb4`, `utf8mb4_unicode_ci` (tìm kiếm tiếng Việt không phân biệt dấu), múi giờ `+00:00` (UTC).
- **Khóa chính & Khóa ngoại**: `id BIGINT AUTO_INCREMENT`; mọi khóa ngoại khai báo tường minh với mặc định `ON DELETE RESTRICT` (chỉ `refresh_tokens.user_id` dùng `ON DELETE CASCADE`).
- **Tiền tệ**: `BIGINT` (đơn vị đồng VND nguyên). `order_items.unit_price` lưu giá cố định tại thời điểm đặt.
- **Trạng thái**: `VARCHAR(30)` ánh xạ `@Enumerated(EnumType.STRING)`, không dùng MySQL `ENUM`.
- **Thời gian**: `DATETIME(3)` lưu UTC (`Instant` trong Java).
- **Optimistic Locking (`version BIGINT`)** áp dụng cho 7 bảng: `orders`, `invoices`, `pickup_slots`, `vouchers`, `ingredients`, `dining_sessions`, `loyalty_accounts`.
- **Soft-delete (`active`, `deleted_at`)** áp dụng cho 3 bảng: `users`, `menu_items`, `vouchers`.
- **Bảng chỉ ghi thêm (Append-only — không bao giờ UPDATE)**: `order_status_history`, `stock_movements`, `loyalty_transactions`, `audit_logs`, `delivery_locations` (`recorded_at`, `received_at`).

> **Bổ sung so với tài liệu nghiệp vụ v2 (31 bảng → 33 bảng)**:
> 1. `refresh_tokens` (module `auth`): lưu SHA-256 hash của refresh token để hỗ trợ xoay vòng và thu hồi khi đăng xuất (mục 6.9).
> 2. `restaurant_info` (module `menu`): lưu thông tin nhà hàng, tọa độ bản đồ và giờ mở cửa để quản trị chỉnh sửa được (mục 4.5).

## 2. Danh sách 33 bảng theo Migration Flyway & Module sở hữu

### `V1__users_and_auth.sql` (4 bảng)
| Bảng | Module | Ghi chú quan trọng |
| --- | --- | --- |
| `users` | `user` | `UNIQUE(username)`, soft-delete (`active`, `deleted_at`), `password_hash` BCrypt |
| `roles` | `user` | `UNIQUE(code)`, seed sẵn 7 vai trò (`ADMIN`, `RECEPTIONIST`, `CHEF`, `WAITER`, `CASHIER`, `DELIVERY_DRIVER`, `CUSTOMER`) |
| `user_roles` | `user` | `UNIQUE(user_id, role_id)`, FK → `users`, `roles` |
| `refresh_tokens` | `auth` | `UNIQUE(token_hash)` (SHA-256 64 ký tự), `ON DELETE CASCADE` theo `users`, lưu `revoked_at` & `replaced_by_token_hash` |

### `V2__tables_and_reservations.sql` (3 bảng)
| Bảng | Module | Ghi chú quan trọng |
| --- | --- | --- |
| `restaurant_tables` | `table` | `UNIQUE(code)`, `capacity`, `floor_area`, `status` |
| `dining_sessions` | `table` | `@Version`, `UNIQUE(session_code)`, FK → `restaurant_tables`, `users` |
| `reservations` | `table` | Index `(restaurant_table_id, reserved_at)`, FK → `restaurant_tables`, `users` |

### `V3__menu_and_restaurant_info.sql` (3 bảng)
| Bảng | Module | Ghi chú quan trọng |
| --- | --- | --- |
| `menu_categories` | `menu` | `UNIQUE(slug)`, `display_order`, `active` |
| `menu_items` | `menu` | `UNIQUE(slug)`, `price BIGINT`, soft-delete (`active`, `deleted_at`), `available`, FK → `menu_categories` |
| `restaurant_info` | `menu` | `name`, `address`, `phone`, `latitude DECIMAL(10,7)`, `longitude DECIMAL(10,7)`, `opening_hours` |

### `V4__orders_and_kitchen.sql` (5 bảng)
| Bảng | Module | Ghi chú quan trọng |
| --- | --- | --- |
| `pickup_slots` | `order` | `@Version`, `UNIQUE(slot_start)`, `max_orders`, `reserved_count` |
| `orders` | `order` | `@Version`, `order_type` (`DINE_IN`/`PICKUP`/`DELIVERY`), `status`, `pickup_code`, `pickup_time`, `voucher_id` (FK thêm ở V8), `subtotal`, `discount`, `delivery_fee`, `total`; Index `(status, pickup_time)`, `(customer_id, created_at)` |
| `order_items` | `order` | `unit_price BIGINT` tại thời điểm đặt, `quantity`, `line_total`, `status`; Index `(order_id)` |
| `order_status_history` | `order` | Append-only (`created_at`), FK → `orders`, `users` |
| `kitchen_tickets` | `kitchen` | `status`, `priority_at`, FK → `orders`, `order_items`, `users`; Index `(status, created_at)` |

### `V5__payments.sql` (4 bảng)
| Bảng | Module | Ghi chú quan trọng |
| --- | --- | --- |
| `shifts` | `payment` | Ca thu ngân (`opening_cash`, `expected_cash`, `actual_cash`, `discrepancy`) |
| `invoices` | `payment` | `@Version`, `UNIQUE(invoice_code)`, FK → `orders`, `dining_sessions`, `shifts`, `users` |
| `payments` | `payment` | `UNIQUE(provider, provider_txn_ref)`, hỗ trợ `CASH`, `VIETQR`, `COD`, `qr_payload` |
| `refunds` | `payment` | Hoàn tiền gắn với `invoices` và `payments` |

### `V6__inventory.sql` (3 bảng)
| Bảng | Module | Ghi chú quan trọng |
| --- | --- | --- |
| `ingredients` | `inventory` | `@Version`, `UNIQUE(code)`, `current_stock`, `min_stock_threshold`, `unit_cost BIGINT` |
| `recipes` | `inventory` | `UNIQUE(menu_item_id, ingredient_id)`, định lượng nguyên liệu mỗi món |
| `stock_movements` | `inventory` | Append-only (`created_at`), lịch sử nhập/xuất/trừ bếp/hao hụt |

### `V7__delivery.sql` (3 bảng)
| Bảng | Module | Ghi chú quan trọng |
| --- | --- | --- |
| `delivery_zones` | `delivery` | `UNIQUE(code)`, `delivery_fee BIGINT`, `estimated_minutes` |
| `deliveries` | `delivery` | `UNIQUE(order_id)`, `cod_amount BIGINT`, `cod_collected`; Index `(status)`, `(assigned_driver_id, status)` |
| `delivery_locations` | `delivery` | Append-only (`recorded_at`, `received_at`), hỗ trợ đồng bộ GPS ngoại tuyến; Index `(delivery_id, recorded_at)` |

### `V8__promotion_and_feedback.sql` (4 bảng)
| Bảng | Module | Ghi chú quan trọng |
| --- | --- | --- |
| `vouchers` | `promotion` | `@Version`, `UNIQUE(code)`, soft-delete (`active`, `deleted_at`), thêm FK `orders.voucher_id → vouchers.id` |
| `voucher_usages` | `promotion` | `UNIQUE(voucher_id, order_id)`, ghi nhận số tiền giảm đã áp dụng |
| `reviews` | `review` | `UNIQUE(order_id)`, điểm đánh giá & nhận xét khách hàng |
| `notifications` | `notification` | Thông báo theo người nhận hoặc vai trò, trạng thái đã đọc |

### `V9__advanced_features.sql` (4 bảng)
| Bảng | Module | Ghi chú quan trọng |
| --- | --- | --- |
| `audit_logs` | `audit` | Append-only (`created_at`), `before_state`/`after_state`; Index `(entity_type, entity_id)`, `(actor_id, created_at)` |
| `idempotency_keys` | `idempotency` | `UNIQUE(user_id, endpoint, idem_key)`, chống tạo đơn/QR trùng |
| `loyalty_accounts` | `loyalty` | `@Version`, `UNIQUE(customer_id)`, `points_balance`, `lifetime_spend`, `tier` |
| `loyalty_transactions` | `loyalty` | Append-only (`created_at`), lịch sử cộng/đổi điểm |

## 3. Dữ liệu seed dev (`db/seed/dev/V1000__dev_reference_data.sql` + `DevDataSeeder`)

Chỉ được nạp khi chạy profile `dev`:
- `restaurant_info` (1 dòng), `restaurant_tables` (`T01`–`T08`), `menu_categories` (3 nhóm: Gà, Cơm, Đồ uống), `menu_items` (15 món), `ingredients` (6 nguyên liệu) + `recipes` (5 món), `delivery_zones` (3 khu vực).
- `DevDataSeeder` tạo idempotent 7 tài khoản theo 7 vai trò bằng mật khẩu từ `DEV_SEED_PASSWORD`.
