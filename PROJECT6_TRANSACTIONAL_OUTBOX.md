# 📦 Project 6: Transactional Outbox Pattern

## 🎯 Mục tiêu

Project 6 minh họa **Transactional Outbox Pattern** - một pattern để đảm bảo events được publish reliably bằng cách lưu vào outbox table trong cùng transaction với business logic.

## 📋 Kiến trúc

```
┌─────────────────────────────────────┐
│   Order Service                     │ (Port 8083)
│                                     │
│   1. Business Logic                 │
│      - Create Order                 │
│      - Save to Order DB             │
│                                     │
│   2. Transactional Outbox           │
│      - Save Event to Outbox Table   │
│      (Same Transaction)             │
│                                     │
│   ┌─────────────────────────────┐  │
│   │   Outbox Table              │  │
│   │   - id                      │  │
│   │   - eventType               │  │
│   │   - payload (JSON)          │  │
│   │   - status (PENDING)        │  │
│   └─────────────────────────────┘  │
└─────────────────────────────────────┘
              │
              │ Outbox Processor (Scheduled)
              │ Polls outbox table
              │
              ▼
         ┌─────────┐
         │  Kafka  │
         │ (Topic) │
         └─────────┘
```

## 🔍 Transactional Outbox Pattern là gì?

**Transactional Outbox Pattern** là cách đảm bảo events được publish reliably bằng cách:
1. Lưu event vào outbox table trong cùng transaction với business logic
2. Separate process (outbox processor) polls outbox table và publishes events
3. Đảm bảo exactly-once delivery

### Đặc điểm:
- ✅ **Transactional**: Event saved trong cùng transaction
- ✅ **Reliable**: Event không bị mất nếu Kafka down
- ✅ **Exactly-once**: Có thể đảm bảo exactly-once delivery
- ✅ **Atomicity**: Nếu business logic fails, event không được saved

### Ưu điểm:
- ✅ **Reliability**: Events không bị mất
- ✅ **Consistency**: Event và business data cùng transaction
- ✅ **Fault Tolerance**: Nếu Kafka down, events được queued
- ✅ **Exactly-once**: Có thể implement exactly-once delivery

### Nhược điểm:
- ❌ **Latency**: Event publishing có delay (polling interval)
- ❌ **Complexity**: Cần outbox table và processor
- ❌ **Polling Overhead**: Polling có overhead
- ❌ **Scaling**: Outbox processor cần coordination

## 🏗️ Cấu trúc Project 6

### Components

1. **OutboxEvent Entity**:
   - Stores events that need to be published
   - Fields: id, aggregateType, aggregateId, eventType, payload, status
   - Status: PENDING, PROCESSING, PUBLISHED, FAILED

2. **OutboxEventService**:
   - Saves events to outbox table
   - Called within same transaction as business logic

3. **OutboxEventProcessor**:
   - Polls outbox table periodically
   - Publishes events to Kafka
   - Handles retries for failed events

4. **Order Service (Updated)**:
   - Uses outbox pattern instead of direct Kafka publishing
   - Saves events to outbox within order creation transaction

## 🚀 Cách chạy

### Bước 1: Đảm bảo Kafka đang chạy

```bash
docker-compose up -d
```

### Bước 2: Chạy Order Service (đã cập nhật)

```bash
cd order-service
mvn spring-boot:run
```

### Bước 3: Test Transactional Outbox Pattern

#### 1. Tạo Order (saves event to outbox):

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

#### 2. Check Outbox Table:

```sql
SELECT * FROM outbox_events WHERE status = 'PENDING';
```

#### 3. Outbox Processor sẽ tự động:
- Poll outbox table mỗi 5 giây
- Publish events to Kafka
- Mark events as PUBLISHED

#### 4. Check Published Events:

```sql
SELECT * FROM outbox_events WHERE status = 'PUBLISHED';
```

## 📊 Flow Diagram

### Order Creation Flow

```
1. User creates order
   ↓
2. Order Service starts transaction
   ↓
3. Save order to Order DB
   ↓
4. Save event to Outbox Table
   ↓
5. Commit transaction
   (If any step fails, all rollback)
   ↓
6. Outbox Processor polls (every 5s)
   ↓
7. Process PENDING events
   ↓
8. Publish to Kafka
   ↓
9. Mark as PUBLISHED
```

### Event Publishing Flow

```
Outbox Processor (Scheduled Job)
    ↓
Query PENDING events (with lock)
    ↓
For each event:
    ├─ Mark as PROCESSING
    ├─ Publish to Kafka
    ├─ Mark as PUBLISHED (success)
    └─ Mark as FAILED (if error)
        ↓
    Retry failed events
```

## ⚡ Benefits

### Before (Direct Kafka Publishing):

```
Create Order
    ↓
Save to DB
    ↓
Publish to Kafka ❌ (if Kafka down, event lost)
```

**Problems:**
- ❌ Event lost if Kafka down
- ❌ No retry mechanism
- ❌ Not transactional with business logic

### After (Transactional Outbox):

```
Create Order
    ↓
Save to DB
    ↓
Save to Outbox ✅ (same transaction)
    ↓
Commit ✅
    ↓
Outbox Processor publishes ✅ (reliable)
```

**Benefits:**
- ✅ Event never lost (stored in DB)
- ✅ Retry mechanism built-in
- ✅ Transactional with business logic

## 🎓 Điểm học được

1. **Transactional Outbox Pattern**: Reliable event publishing
2. **Exactly-once Delivery**: Đảm bảo events không duplicate
3. **Fault Tolerance**: Events không bị mất nếu Kafka down
4. **Event Sourcing**: Foundation cho event sourcing

## ⚠️ Trade-offs

### Ưu điểm:
- ✅ **Reliability**: Events không bị mất
- ✅ **Consistency**: Event và business data cùng transaction
- ✅ **Fault Tolerance**: Nếu Kafka down, events queued
- ✅ **Exactly-once**: Có thể implement exactly-once delivery

### Nhược điểm:
- ❌ **Latency**: Event publishing có delay (polling)
- ❌ **Complexity**: Cần outbox table và processor
- ❌ **Polling Overhead**: Polling có overhead
- ❌ **Scaling**: Outbox processor cần coordination

## 🔄 So sánh với các Approaches khác

| Approach | Reliability | Latency | Complexity |
|---------|------------|---------|------------|
| **Direct Kafka** | Low | Low | Low |
| **Transactional Outbox** | High | Medium | Medium |
| **CDC (Change Data Capture)** | High | Low | High |

## 📚 Use Cases

**Transactional Outbox Pattern phù hợp khi:**
- ✅ Cần đảm bảo events không bị mất
- ✅ Cần exactly-once delivery
- ✅ Business logic và event publishing phải transactional
- ✅ Có thể chấp nhận latency nhỏ (polling)

**Không phù hợp khi:**
- ❌ Cần real-time event publishing (use CDC)
- ❌ Very simple application không cần reliability cao
- ❌ Cannot accept any latency

## 🔧 Configuration

### Polling Interval

**Default:** 5 seconds

Có thể thay đổi trong `OutboxEventProcessor.java`:
```java
@Scheduled(fixedRate = 5000) // 5 seconds
```

### Retry Configuration

**Max Retries:** 5

Có thể thay đổi trong `OutboxEventRepository.java`:
```java
@Query("SELECT e FROM OutboxEvent e WHERE e.status = 'FAILED' AND e.retryCount < 5")
```

### Kafka Producer Settings

```yaml
spring:
  kafka:
    producer:
      acks: all
      enable-idempotence: true
```

## 🐛 Troubleshooting

### Lỗi: Events không được published

**Giải pháp:**
1. Kiểm tra outbox processor đang chạy
2. Kiểm tra Kafka connection
3. Kiểm tra outbox table có PENDING events không

### Lỗi: Events bị duplicate

**Giải pháp:**
1. Enable idempotence trong Kafka producer
2. Use pessimistic locking trong outbox processor
3. Implement deduplication logic

### Lỗi: High latency

**Giải pháp:**
1. Giảm polling interval
2. Use Change Data Capture (CDC) instead
3. Implement async outbox processor

## 📚 Next Steps

Sau khi hiểu Project 6:
- **Project 7**: Event Sourcing Pattern - Events as source of truth
- **Project 8**: Saga Pattern - Distributed transactions

## 🔗 Related Patterns

- **Database-per-Service** (Project 1): Mỗi service có DB riêng
- **Event-Driven** (Project 5): Async communication với Kafka
- **Event Sourcing** (Project 7): Events as source of truth
- **Saga** (Project 8): Orchestrate events cho distributed transactions

## 💡 Best Practices

1. **Idempotency**: Event handlers phải idempotent
2. **Locking**: Use pessimistic locking để tránh duplicate processing
3. **Retry**: Implement exponential backoff cho retries
4. **Monitoring**: Monitor outbox lag và failed events
5. **CDC Alternative**: Consider CDC (Debezium) cho better performance

## 🎯 Real-world Example

**E-commerce Order Processing:**
- Order created → Save to DB + Save event to outbox
- Outbox processor publishes OrderCreatedEvent
- Notification Service receives event
- Inventory Service receives event
- Payment Service receives event

**Benefits:**
- If Kafka down during order creation, event không bị mất
- Event được queued và published later
- Exactly-once delivery guaranteed

## 🔄 Advanced: Change Data Capture (CDC)

For better performance, consider CDC instead of polling:

**CDC with Debezium:**
- Monitors database changes
- Publishes events automatically
- Lower latency than polling
- More complex setup

**Trade-off:**
- CDC: Lower latency, higher complexity
- Polling: Higher latency, lower complexity
