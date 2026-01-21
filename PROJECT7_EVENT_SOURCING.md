# 🧾 Project 7: Event Sourcing Pattern (Events as Source of Truth)

## 🎯 Mục tiêu

Project 7 minh hoạ **Event Sourcing**: thay vì lưu “state hiện tại” của Order, ta lưu **chuỗi events bất biến** (immutable) vào **Event Store**. Trạng thái Order được dựng lại bằng cách **replay** events.

## ✅ Bạn sẽ học được

- **Event Store** table (append-only)
- **Aggregate** được dựng lại từ events
- **Time-travel / audit**: xem lại event stream
- Mối liên hệ với **CQRS** (projection) và **Outbox** (publish event đáng tin cậy)

## 🏗️ Thành phần trong repo

- **Service mới**: `order-event-sourcing-service` (Port **8088**)
- **DB Event Store**: MySQL `order_eventstoredb` (Port **3312**)
- **Event table**: `order_events`

## 📡 API Endpoints

Thông qua API Gateway:

- **Create order (append events)**  
  `POST /api/event-sourcing/orders`

- **Get order state (replay events)**  
  `GET /api/event-sourcing/orders/{orderId}`

- **Get raw event stream**  
  `GET /api/event-sourcing/orders/{orderId}/events`

## 🚀 Chạy nhanh

1) Start infra:

```bash
docker-compose up -d
```

2) Run service:

```bash
cd order-event-sourcing-service
mvn spring-boot:run
```

## 🧪 Test nhanh

### 1) Create order

```bash
curl -X POST http://localhost:8080/api/event-sourcing/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "items": [
      { "productId": 101, "quantity": 2, "price": 15000000 },
      { "productId": 202, "quantity": 1, "price": 5000000 }
    ]
  }'
```

### 2) Get state (rebuild by replay)

```bash
curl http://localhost:8080/api/event-sourcing/orders/<orderId>
```

### 3) Get event stream

```bash
curl http://localhost:8080/api/event-sourcing/orders/<orderId>/events
```

## 🧠 Ghi chú quan trọng

- Ở demo này, `orderId` được tạo đơn giản bằng `System.currentTimeMillis()` để tập trung vào Event Sourcing flow.
- Trong production:
  - Dùng ID generator chuẩn (UUID/Snowflake/DB sequence)
  - Thêm **snapshotting** khi event stream dài
  - Tách **projection read-model** (CQRS) để query nhanh
  - Kết hợp **Transactional Outbox** + Kafka để publish domain events đáng tin cậy

