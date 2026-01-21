# 📨 Project 5: Event-Driven Microservices với Kafka

## 🎯 Mục tiêu

Project 5 minh họa **Event-Driven Microservices Pattern** - giao tiếp async giữa các services thông qua message broker (Kafka), giúp loose coupling và scalability cao.

## 📋 Kiến trúc

```
┌──────────────┐
│Order Service │ (Port 8083)
│  (Producer)  │
└──────┬───────┘
       │
       │ Publish Events
       │
       ▼
┌──────────────┐
│    Kafka     │ (Port 9092)
│  (Broker)    │
│  Topics:     │
│  - order-    │
│    created   │
│  - order-    │
│    status-   │
│    changed   │
│  - product-  │
│    stock-low │
└──────┬───────┘
       │
       │ Subscribe to Events
       │
       ▼
┌──────────────┐
│Notification  │ (Port 8087)
│  Service     │
│ (Consumer)   │
└──────────────┘
```

## 🔍 Event-Driven Pattern là gì?

**Event-Driven Architecture** là kiến trúc mà các services giao tiếp qua events (asynchronous messages) thay vì direct API calls.

### Đặc điểm:
- ✅ **Async Communication**: Services không block chờ response
- ✅ **Loose Coupling**: Services không biết về nhau trực tiếp
- ✅ **Event Bus**: Kafka đóng vai trò message broker
- ✅ **Pub/Sub Pattern**: Publisher/Subscriber pattern

### Ưu điểm:
- ✅ **Loose Coupling**: Services độc lập, dễ maintain
- ✅ **Scalability**: Dễ scale từng service độc lập
- ✅ **Resilience**: Nếu một service down, events vẫn được lưu
- ✅ **Performance**: Non-blocking, không chờ response

### Nhược điểm:
- ❌ **Complexity**: Tăng complexity với message broker
- ❌ **Eventual Consistency**: Data consistency phức tạp hơn
- ❌ **Debugging**: Khó debug khi có nhiều events
- ❌ **Message Ordering**: Cần handle message ordering

## 🏗️ Cấu trúc Project 5

### Components

1. **Kafka Broker** (Port 9092):
   - Message broker cho event streaming
   - Topics: `order-created`, `order-status-changed`, `product-stock-low`

2. **Order Service** (Producer):
   - Publishes `OrderCreatedEvent` khi order được tạo
   - Sử dụng `KafkaTemplate` để publish events

3. **Notification Service** (Consumer):
   - Subscribes to các events
   - Creates notifications khi nhận events
   - Lưu notifications vào database

### Event Flow

```
1. User creates order
   ↓
2. Order Service saves order to DB
   ↓
3. Order Service publishes OrderCreatedEvent to Kafka
   ↓
4. Notification Service receives event (async)
   ↓
5. Notification Service creates notification
   ↓
6. User receives notification
```

## 🚀 Cách chạy

### Bước 1: Khởi động Kafka và Databases

```bash
docker-compose up -d
```

Sẽ có thêm:
- **Zookeeper** (Port 2181)
- **Kafka** (Port 9092)
- **Notification DB** (Port 3311)

### Bước 2: Chạy các Services

**Order Service:**
```bash
cd order-service
mvn spring-boot:run
```

**Notification Service:**
```bash
cd notification-service
mvn spring-boot:run
```

### Bước 3: Test Event-Driven Flow

#### 1. Tạo Order (triggers event):

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 1,
    "items": [
      {
        "productId": 1,
        "quantity": 2
      }
    ]
  }'
```

#### 2. Check Notifications (created by Notification Service):

```bash
curl http://localhost:8080/api/notifications/user/1
```

**Expected Result:**
- Order được tạo thành công
- OrderCreatedEvent được publish to Kafka
- Notification Service nhận event và tạo notification
- User nhận notification về order

## 📡 Kafka Topics

### Topics được sử dụng:

1. **order-created**:
   - Publisher: Order Service
   - Subscribers: Notification Service
   - Event: `OrderCreatedEvent`

2. **order-status-changed**:
   - Publisher: Order Service (future)
   - Subscribers: Notification Service
   - Event: `OrderStatusChangedEvent`

3. **product-stock-low**:
   - Publisher: Product Service (future)
   - Subscribers: Notification Service
   - Event: `ProductStockLowEvent`

## 📊 Event Flow Diagram

### Order Created Flow

```
User creates order
    ↓
Order Service
    ├─ Save order to DB
    └─ Publish OrderCreatedEvent
         ↓
    Kafka Topic: order-created
         ↓
Notification Service (Async)
    ├─ Receive event
    ├─ Create notification
    └─ Save to DB
```

### Benefits of Async Flow

- ✅ Order Service không cần chờ Notification Service
- ✅ Nếu Notification Service down, events vẫn được lưu trong Kafka
- ✅ Notification Service có thể xử lý events sau
- ✅ Dễ scale Notification Service độc lập

## 🎓 Điểm học được

1. **Event-Driven Architecture**: Services giao tiếp qua events
2. **Kafka Integration**: Sử dụng Spring Kafka cho pub/sub
3. **Async Communication**: Non-blocking communication
4. **Loose Coupling**: Services độc lập với nhau

## ⚡ So sánh với Sync Communication

| Aspect | Sync (HTTP) | Async (Kafka) |
|--------|-------------|---------------|
| **Coupling** | Tight (know endpoints) | Loose (don't know each other) |
| **Performance** | Blocking | Non-blocking |
| **Reliability** | Fail if service down | Events queued |
| **Scalability** | Limited | High |
| **Complexity** | Low | Medium |

## ⚠️ Trade-offs

### Ưu điểm:
- ✅ **Loose Coupling**: Services độc lập
- ✅ **Resilience**: Events không bị mất nếu service down 
- ✅ **Scalability**: Dễ scale từng service
- ✅ **Performance**: Non-blocking

### Nhược điểm:
- ❌ **Complexity**: Cần message broker
- ❌ **Eventual Consistency**: Data có thể inconsistent tạm thời
- ❌ **Debugging**: Khó debug event flow
- ❌ **Message Ordering**: Cần handle ordering

## 🔄 So sánh với các Patterns khác

| Pattern | Communication | Coupling | Consistency |
|---------|--------------|----------|-------------|
| **API Composition** | Sync HTTP | Tight | Strong |
| **Event-Driven** | Async Events | Loose | Eventual |
| **CQRS** | Events (internal) | Medium | Eventual |
| **Saga** | Events/Commands | Medium | Eventual |

## 📚 Use Cases

**Event-Driven Pattern phù hợp khi:**
- ✅ Services cần loose coupling
- ✅ High scalability requirements
- ✅ Real-time updates needed
- ✅ Multiple consumers cho cùng events
- ✅ Có thể chấp nhận eventual consistency

**Không phù hợp khi:**
- ❌ Cần strong consistency
- ❌ Simple application không cần complexity
- ❌ Low latency requirements (sync better)

## 🔧 Configuration

### Kafka Configuration

**Producer (Order Service):**
```yaml
spring:
  kafka:
    bootstrap-servers: localhost:9092
```

**Consumer (Notification Service):**
```yaml
spring:
  kafka:
    bootstrap-servers: localhost:9092
    consumer:
      group-id: notification-service
      auto-offset-reset: earliest
```

### Topics Auto-creation

Kafka tự động tạo topics khi `AUTO_CREATE_TOPICS_ENABLE=true`

## 🐛 Troubleshooting

### Lỗi: Kafka không connect được

**Giải pháp:**
1. Kiểm tra Kafka container đang chạy: `docker ps`
2. Kiểm tra Kafka logs: `docker logs kafka`
3. Đảm bảo port 9092 không bị conflict

### Lỗi: Events không được consume

**Giải pháp:**
1. Kiểm tra consumer group ID
2. Kiểm tra topic name đúng không
3. Kiểm tra logs của Notification Service

### Lỗi: Event serialization error

**Giải pháp:**
1. Đảm bảo event classes match giữa producer và consumer
2. Kiểm tra JSON serialization settings

## 📚 Next Steps

Sau khi hiểu Project 5:
- **Project 6**: Transactional Outbox Pattern - Reliable event publishing
- **Project 7**: Event Sourcing Pattern - Events as source of truth
- **Project 8**: Saga Pattern - Distributed transactions

## 🔗 Related Patterns

- **Database-per-Service** (Project 1): Mỗi service có DB riêng
- **CQRS** (Project 4): Internal events để sync models
- **Transactional Outbox** (Project 6): Reliable event publishing
- **Saga** (Project 8): Orchestrate events cho distributed transactions

## 💡 Best Practices

1. **Event Design**: Design events tốt, clear naming
2. **Idempotency**: Event handlers phải idempotent
3. **Error Handling**: Handle errors gracefully
4. **Monitoring**: Monitor Kafka lag và consumer health
5. **Schema Evolution**: Plan cho event schema changes

## 🎯 Real-world Example

**E-commerce Platform:**
- Order Service publishes `OrderCreatedEvent`
- Notification Service sends email/SMS
- Inventory Service updates stock
- Analytics Service tracks metrics
- Payment Service processes payment

**Benefits:**
- Order Service không cần biết về các services khác
- Dễ thêm services mới (chỉ cần subscribe to events)
- Scale từng service độc lập
