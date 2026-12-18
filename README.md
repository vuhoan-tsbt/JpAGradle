# Java Microservices Practice: JWT + Apache Kafka + Choreography-based Saga

Project thực hành kiến trúc Microservices với **Spring Boot 3 (Java 17)**, tập trung ôn 3 chủ đề cốt lõi:
1. **JWT Authentication & Stateless Authorization** (`jjwt 0.12.6`, Access Token + Refresh Token, xác thực độc lập tại từng microservice mà không cần gọi lại `auth-service`).
2. **Apache Kafka (KRaft mode)** (Producer/Consumer JSON, Partition key bằng `orderId` để giữ thứ tự event, Idempotency chống xử lý trùng message, theo dõi trực quan bằng Kafka UI).
3. **Choreography-based Saga Pattern** (Giao dịch phân tán qua 3 service `Order` -> `Payment` -> `Inventory`, kèm **Compensating Transaction** hoàn tiền khi bước cuối thất bại).

---

## 1. Kiến trúc & Luồng Saga

### Danh sách Modules
| Module | Port | Database | Vai trò |
| :--- | :--- | :--- | :--- |
| `common` | - | - | Kafka Events, Topic constants, `JwtService`, `JwtAuthenticationFilter`, `GlobalExceptionHandler`, `CorsConfigHelper` |
| `api-gateway` | `8080` | - | Spring Cloud Gateway MVC gom toàn bộ `/api/**` về 1 cổng duy nhất |
| `auth-service` | `8081` | `auth_db` | Đăng ký, đăng nhập, **Refresh Token Rotation** + **Logout Revocation** (`POST /api/auth/logout`) |
| `order-service` | `8082` | `order_db` | **Transactional Outbox Pattern** (`outbox_events` + `OutboxRelayScheduler`), Kafka Retry + DLT |
| `payment-service` | `8083` | `payment_db` | Ví tiền (mặc định `5000.00`), **Optimistic Locking (`@Version`)**, Refund compensation, Kafka Retry + DLT |
| `inventory-service` | `8084` | `inventory_db` | Tồn kho (`IPHONE-15`, `MACBOOK-M3`, `AIRPODS-PRO`), **Optimistic Locking (`@Version`)**, Kafka Retry + DLT |

### Sơ đồ luồng Choreography Saga

```mermaid
sequenceDiagram
    actor User
    participant Auth as auth-service (8081)
    participant Order as order-service (8082)
    participant Kafka as Apache Kafka (9092)
    participant Payment as payment-service (8083)
    participant Inventory as inventory-service (8084)

    User->>Auth: POST /api/auth/login
    Auth-->>User: Access Token + Refresh Token (JWT)

    User->>Order: POST /api/orders (Bearer JWT)
    Note over Order: Verify JWT statelessly<br/>Save Order (PENDING)
    Order->>Kafka: Publish OrderCreatedEvent [order-events]

    Kafka->>Payment: Consume OrderCreatedEvent
    alt Đủ số dư ví
        Note over Payment: Deduct wallet<br/>Save Payment (COMPLETED)
        Payment->>Kafka: Publish PaymentProcessedEvent(COMPLETED) [payment-events]

        Kafka->>Inventory: Consume PaymentProcessedEvent
        alt Đủ tồn kho (Happy Path)
            Note over Inventory: Deduct stock<br/>Save Reservation (RESERVED)
            Inventory->>Kafka: Publish InventoryProcessedEvent(RESERVED) [inventory-events]
            Kafka->>Order: Consume InventoryProcessedEvent
            Note over Order: Order -> COMPLETED
        else Hết hàng (Compensating Transaction!)
            Note over Inventory: Save Reservation (FAILED)
            Inventory->>Kafka: Publish InventoryProcessedEvent(FAILED) [inventory-events]
            Kafka->>Payment: Consume InventoryProcessedEvent(FAILED)
            Note over Payment: REFUND wallet!<br/>Payment -> REFUNDED
            Kafka->>Order: Consume InventoryProcessedEvent(FAILED)
            Note over Order: Order -> CANCELLED
        end
    else Không đủ tiền (Early Rollback)
        Note over Payment: Save Payment (FAILED)
        Payment->>Kafka: Publish PaymentProcessedEvent(FAILED) [payment-events]
        Kafka->>Order: Consume PaymentProcessedEvent(FAILED)
        Note over Order: Order -> CANCELLED
    end
```

---

## 2. Yêu cầu môi trường & Cách chạy

### Yêu cầu
- **Java 17+**
- **Maven 3.9+** (hoặc chạy trực tiếp bằng IntelliJ IDEA)
- **Docker Desktop** (chạy PostgreSQL, Kafka, Kafka UI)

### Bước 1: Khởi chạy Hạ tầng (PostgreSQL + Kafka + Kafka UI)
```bash
docker compose up -d
```
- **PostgreSQL**: `localhost:5432` (tự tạo 4 database: `auth_db`, `order_db`, `payment_db`, `inventory_db`)
- **Kafka Broker**: `localhost:9092`
- **Kafka UI**: mở trình duyệt tại http://localhost:8090 để xem Topics & Messages trực tiếp.

### Bước 2: Build project
```bash
mvn clean install -DskipTests
```

### Bước 3: Chạy các Microservices (mở terminal riêng hoặc Run từ IntelliJ)
```bash
# Optional: API Gateway (gom toàn bộ API về http://localhost:8080)
mvn -pl api-gateway spring-boot:run

# Terminal 1
mvn -pl auth-service spring-boot:run

# Terminal 2
mvn -pl order-service spring-boot:run

# Terminal 3
mvn -pl payment-service spring-boot:run

# Terminal 4
mvn -pl inventory-service spring-boot:run
```

> **Kết nối với Frontend Vue (`D:\FE-TT`, port `600`)**: FE có thể gọi trực tiếp qua Vite Proxy tới 4 port `8081–8084` hoặc gọi thẳng qua `api-gateway` (`8080`). CORS đã được cấu hình sẵn cho `http://localhost:600`.

### Các mẫu Production Pattern đã tích hợp
- **Transactional Outbox Pattern (`order-service`)**: `Order` và `OutboxEvent` được lưu trong cùng một DB transaction; `OutboxRelayScheduler` đẩy lên Kafka mỗi 500ms và tự retry nếu Kafka tạm gián đoạn.
- **Kafka Retry + Dead Letter Topic (DLT)**: Các consumer đều dùng `@RetryableTopic` (3 lần, exponential backoff 1s → 2s) và `@DltHandler` ghi nhận message lỗi.
- **Refresh Token Rotation & Logout (`auth-service`)**: Lưu SHA-256 hash của Refresh Token vào bảng `refresh_tokens`; khi refresh sẽ revoke token cũ và cấp cặp token mới; hỗ trợ `POST /api/auth/logout`.
- **Optimistic Locking (`@Version`)**: Bảo vệ `Wallet` và `ProductInventory` khỏi race condition khi nhiều request/event cập nhật đồng thời.
- **Global Exception Handler (`common`)**: Tự động kích hoạt qua Spring Boot AutoConfiguration, trả về `ApiErrorResponse` JSON thống nhất.

---

## 3. Thực hành Test 3 Kịch bản Saga + JWT

> Lưu ý: Ví mặc định của mỗi user mới là **5000.00**.  
> Kho hàng seed sẵn: `IPHONE-15` (tồn kho **5**), `MACBOOK-M3` (tồn kho **2**), `AIRPODS-PRO` (tồn kho **10**).

### Bước chuẩn bị: Đăng ký & lấy JWT Access Token
```bash
curl -X POST http://localhost:8081/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{"username":"alice","password":"password123"}'
```
Copy `accessToken` trong response và đặt biến `TOKEN=<accessToken>`.

Kiểm tra JWT hoạt động trên `auth-service` và xem ví trên `payment-service`:
```bash
curl -H "Authorization: Bearer $TOKEN" http://localhost:8081/api/auth/me
curl -H "Authorization: Bearer $TOKEN" http://localhost:8083/api/payments/wallet
curl http://localhost:8084/api/inventory
```

---

### Kịch bản 1: Happy Path (Thành công toàn bộ)
Đặt mua **1** `IPHONE-15` giá `1000` (Tổng `1000 <= 5000`, tồn kho `1 <= 5`):
```bash
curl -X POST http://localhost:8082/api/orders \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"productCode":"IPHONE-15","quantity":1,"unitPrice":1000}'
```
Sau ~1 giây, kiểm tra kết quả:
- `GET http://localhost:8082/api/orders` -> Đơn hàng có trạng thái **`COMPLETED`**.
- `GET http://localhost:8083/api/payments/wallet` -> Số dư còn **`4000.00`**.
- `GET http://localhost:8084/api/inventory` -> `IPHONE-15` còn **`4`**.

---

### Kịch bản 2: Lỗi thanh toán (Không đủ tiền - Rollback sớm)
Đặt mua **1** `MACBOOK-M3` giá `9999` (vượt số dư ví `4000`):
```bash
curl -X POST http://localhost:8082/api/orders \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"productCode":"MACBOOK-M3","quantity":1,"unitPrice":9999}'
```
Kiểm tra kết quả:
- `GET http://localhost:8082/api/orders` -> Trạng thái **`CANCELLED`**, `failureReason`: `"Payment failed: Insufficient balance..."`.
- `GET http://localhost:8083/api/payments/wallet` -> Số dư giữ nguyên **`4000.00`**.
- `GET http://localhost:8084/api/inventory` -> `MACBOOK-M3` vẫn còn **`2`** (không bị trừ).

---

### Kịch bản 3: Lỗi tồn kho -> Compensating Transaction (Hoàn tiền!)
Đặt mua **10** `MACBOOK-M3` giá `100` (Tổng tiền `1000 <= 4000` nên **Payment trừ tiền thành công**, nhưng kho chỉ còn `2` nên **Inventory thất bại**!):
```bash
curl -X POST http://localhost:8082/api/orders \
  -H "Authorization: Bearer $TOKEN" \
  -H "Content-Type: application/json" \
  -d '{"productCode":"MACBOOK-M3","quantity":10,"unitPrice":100}'
```
Quan sát log ở 3 terminal (`payment-service` -> `inventory-service` -> `payment-service` refund & `order-service` cancel) và kiểm tra lại:
- `GET http://localhost:8082/api/orders` -> Trạng thái **`CANCELLED`**, `failureReason`: `"Inventory failed: Insufficient stock... (Payment refunded)"`.
- `GET http://localhost:8083/api/payments/wallet` -> Số dư đã được hoàn lại nguyên vẹn **`4000.00`**!
- `GET http://localhost:8083/api/payments/history` -> Giao dịch của đơn hàng này có trạng thái **`REFUNDED`**!
- Mở **Kafka UI** (`http://localhost:8090`) để xem toàn bộ chuỗi event qua 3 topic `order-events`, `payment-events`, `inventory-events`.

---

## 4. Gợi ý bài tập mở rộng để ôn sâu hơn

Sau khi chạy mượt bản gốc, bạn có thể tự nâng cấp theo thứ tự độ khó:
1. **JWT nâng cao**:
   - Đổi từ đối xứng `HS256` sang bất đối xứng **`RS256`** (`auth-service` giữ Private Key để ký, expose endpoint `/.well-known/jwks.json`, các service khác dùng Public Key để verify).
   - Thêm cơ chế **Logout / Revoke Refresh Token** bằng Redis hoặc bảng `refresh_tokens` trong DB.
2. **Kafka nâng cao**:
   - Cấu hình **Dead Letter Topic (DLT)** với `@RetryableTopic` của Spring Kafka khi gặp lỗi mạng/DB tạm thời.
   - Chạy thử 2 instance của `payment-service` cùng `group-id` để quan sát Kafka chia Partition (Consumer Group Rebalancing).
3. **Saga nâng cao (Production-grade)**:
   - Áp dụng **Transactional Outbox Pattern**: thay vì gọi `orderRepository.save()` rồi `kafkaTemplate.send()` trực tiếp (có nguy cơ dual-write nếu Kafka sập ngay sau khi commit DB), hãy lưu event vào bảng `outbox_events` trong cùng DB transaction rồi dùng scheduled poller hoặc Debezium CDC đẩy lên Kafka.
   - Thêm bước thứ 4: `shipping-service` (lắng nghe `InventoryProcessedEvent(RESERVED)`). Nếu Shipping lỗi -> phải compensate cả `inventory-service` (cộng lại tồn kho) lẫn `payment-service` (hoàn tiền)!
