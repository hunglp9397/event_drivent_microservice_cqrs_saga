# 🔀 Project 4: CQRS Pattern

## 🎯 Mục tiêu

Project 4 minh họa **CQRS Pattern (Command Query Responsibility Segregation)** - tách riêng Command (write) và Query (read) models để tối ưu từng operation riêng biệt.

## 📋 Kiến trúc

```
┌──────────────────────────────────────┐
│   Product CQRS Service               │ (Port 8086)
│                                      │
│   ┌─────────────┐  ┌─────────────┐  │
│   │   Command   │  │    Query    │  │
│   │   (Write)   │  │   (Read)    │  │
│   └──────┬──────┘  └──────▲──────┘  │
│          │                │          │
│          ▼                │          │
│   ┌─────────────┐         │          │
│   │ Write Model │         │          │
│   │ (products_  │         │          │
│   │  write)     │         │          │
│   └──────┬──────┘         │          │
│          │                │          │
│          │  Events        │          │
│          └───────────────►│          │
│                           │          │
│                    ┌──────▼──────┐  │
│                    │ Read Model  │  │
│                    │ (products_  │  │
│                    │  read)      │  │
│                    └─────────────┘  │
└──────────────────────────────────────┘
         │                    │
         ▼                    ▼
   Write Database      Read Database
   (Same DB, diff tables for simplicity)
```

## 🔍 CQRS Pattern là gì?

**CQRS (Command Query Responsibility Segregation)** là pattern tách riêng:
- **Commands** (Write operations): Create, Update, Delete
- **Queries** (Read operations): Get, Search, Filter

Mỗi side có model riêng, optimized cho mục đích riêng.

### Đặc điểm:
- ✅ **Separate Models**: Write model và Read model khác nhau
- ✅ **Optimized**: Mỗi model optimized cho operation của nó
- ✅ **Event Sync**: Events để sync giữa write và read models
- ✅ **Independent Scaling**: Scale read/write độc lập

### Ưu điểm:
- ✅ **Optimized Reads**: Read model có thể denormalized, indexed tốt hơn
- ✅ **Optimized Writes**: Write model simple, normalized
- ✅ **Independent Scale**: Scale read/write operations độc lập
- ✅ **Flexibility**: Có thể thay đổi read model không ảnh hưởng write

### Nhược điểm:
- ❌ **Complexity**: Tăng complexity, cần maintain 2 models
- ❌ **Eventual Consistency**: Read model có thể stale một chút
- ❌ **Overhead**: Cần event handling để sync
- ❌ **Storage**: Cần storage cho cả 2 models

## 🏗️ Cấu trúc Project 4

### Product CQRS Service

Service này tách riêng Command và Query sides:

1. **Command Side (Write)**:
   - `ProductWriteEntity`: Normalized model, source of truth
   - `ProductCommandService`: Handles create, update, delete
   - `ProductCommandController`: POST, PUT, DELETE endpoints

2. **Query Side (Read)**:
   - `ProductReadEntity`: Denormalized model, optimized for reads
   - `ProductQueryService`: Handles all read operations
   - `ProductQueryController`: GET endpoints

3. **Event Sync**:
   - `ProductEvent`: Domain events (PRODUCT_CREATED, PRODUCT_UPDATED, PRODUCT_DELETED)
   - `ProductEventHandler`: Listens events và update read model

### Components

#### 1. Write Model (Command Side)

**ProductWriteEntity**:
- Normalized, simple structure
- Source of truth
- Optimized for writes
- Has version field for optimistic locking

```java
- id, sku, name, description
- price, stockQuantity, status
- createdAt, updatedAt
- version (optimistic locking)
```

#### 2. Read Model (Query Side)

**ProductReadEntity**:
- Denormalized, optimized for reads
- Has indexes for common queries
- Denormalized fields:
  - `priceDisplay`: Formatted price string
  - `stockStatus`: Pre-calculated status (IN_STOCK, LOW_STOCK, OUT_OF_STOCK)
  - `searchText`: Full-text search field
  - `category`, `tags`: For filtering

```java
- All fields from write model
- priceDisplay: "$150.00"
- stockStatus: "IN_STOCK"
- searchText: "laptop gaming high performance"
- category, tags
- Multiple indexes
```

#### 3. Events

**ProductEvent**:
- `PRODUCT_CREATED`: When product created
- `PRODUCT_UPDATED`: When product updated
- `PRODUCT_DELETED`: When product deleted

Events sync write model changes to read model.

## 🚀 Cách chạy

### Bước 1: Khởi động Database

```bash
docker-compose up -d
```

Sẽ có thêm database `product-cqrs-db` (port 3310)

### Bước 2: Chạy Product CQRS Service

```bash
cd product-cqrs-service
mvn spring-boot:run
```

### Bước 3: Test APIs

#### Commands (Write Operations)

**Create Product:**
```bash
curl -X POST http://localhost:8080/api/cqrs/products/commands \
  -H "Content-Type: application/json" \
  -d '{
    "sku": "LAP-001",
    "name": "Laptop Gaming",
    "description": "High performance gaming laptop",
    "price": 15000000,
    "stockQuantity": 10,
    "status": "ACTIVE"
  }'
```

**Update Product:**
```bash
curl -X PUT http://localhost:8080/api/cqrs/products/commands/1 \
  -H "Content-Type: application/json" \
  -d '{
    "price": 14000000,
    "stockQuantity": 5
  }'
```

**Delete Product:**
```bash
curl -X DELETE http://localhost:8080/api/cqrs/products/commands/1
```

#### Queries (Read Operations)

**Get All Products:**
```bash
curl http://localhost:8080/api/cqrs/products/queries
```

**Get Product by ID:**
```bash
curl http://localhost:8080/api/cqrs/products/queries/1
```

**Search Products:**
```bash
curl "http://localhost:8080/api/cqrs/products/queries/search?keyword=laptop"
```

**Get Products by Price Range:**
```bash
curl "http://localhost:8080/api/cqrs/products/queries/price?minPrice=10000000&maxPrice=20000000"
```

**Get Low Stock Products:**
```bash
curl "http://localhost:8080/api/cqrs/products/queries/low-stock?threshold=10"
```

**Get Available Products Ordered by Price:**
```bash
curl http://localhost:8080/api/cqrs/products/queries/available/price
```

## 📊 Flow Diagram

### Command Flow (Write)

```
Client POST/PUT/DELETE
    ↓
Command Controller
    ↓
Command Service
    ↓
Write Model (Save)
    ↓
Publish Event
    ↓
Event Handler
    ↓
Update Read Model (Async)
```

### Query Flow (Read)

```
Client GET Request
    ↓
Query Controller
    ↓
Query Service
    ↓
Read Model (Fast Query with Indexes)
    ↓
Return Response
```

## 🔄 Event Sync Flow

```
Write Model Changed
    ↓
Publish ProductEvent
    ↓
@EventListener receives event
    ↓
Update Read Model
    - Denormalize data
    - Calculate derived fields
    - Update indexes
    ↓
Read Model Synced
```

### Event Types

1. **PRODUCT_CREATED**:
   - Create read model entity
   - Denormalize: priceDisplay, stockStatus, searchText

2. **PRODUCT_UPDATED**:
   - Update read model entity
   - Re-calculate derived fields

3. **PRODUCT_DELETED**:
   - Delete from read model

## ⚡ Performance Comparison

### Traditional Approach (Single Model)

```
Write: Normalized model - fast
Read: Same normalized model - slower (need joins for denormalized data)
```

### CQRS Approach

```
Write: Normalized model - fast
Read: Denormalized model with indexes - very fast!
```

**Benefits:**
- ✅ Read queries có indexes tối ưu
- ✅ Denormalized fields sẵn sàng, không cần tính toán
- ✅ Search text field sẵn sàng cho full-text search
- ✅ Scale read/write độc lập

## 🎓 Điểm học được

1. **CQRS Pattern**: Tách riêng Command và Query models
2. **Event-Driven Sync**: Dùng events để sync write -> read
3. **Model Optimization**: Mỗi model optimized cho mục đích riêng
4. **Eventual Consistency**: Read model có thể stale một chút

## ⚠️ Trade-offs

### Ưu điểm:
- ✅ **Optimized Reads**: Read model có indexes và denormalized fields
- ✅ **Optimized Writes**: Write model simple và normalized
- ✅ **Independent Scale**: Scale read/write độc lập
- ✅ **Flexibility**: Có thể thay đổi read model không ảnh hưởng write

### Nhược điểm:
- ❌ **Complexity**: Tăng complexity (2 models, events)
- ❌ **Eventual Consistency**: Read model có thể stale
- ❌ **Overhead**: Cần event handling
- ❌ **Storage**: Cần storage cho cả 2 models

## 🔄 So sánh với các Patterns khác

| Pattern | Model | Consistency | Complexity |
|---------|-------|-------------|------------|
| **Traditional** | Single | Strong | Low |
| **CQRS** | Separate | Eventual | Medium |
| **Materialized View** | Separate | Eventual | Medium |
| **Event Sourcing** | Event Store | Strong | High |

## 📚 Use Cases

**CQRS Pattern phù hợp khi:**
- ✅ Read và Write patterns rất khác nhau
- ✅ Read operations nhiều hơn write rất nhiều
- ✅ Cần optimize reads với denormalized data
- ✅ Cần scale read/write độc lập
- ✅ Có thể chấp nhận eventual consistency

**Không phù hợp khi:**
- ❌ Read/write patterns giống nhau
- ❌ Cần strong consistency
- ❌ Application đơn giản, không cần optimization
- ❌ Team nhỏ, không có resources để maintain complexity

## 🔧 Configuration

### Database

- **Write Database**: `productcqrs_writedb` (MySQL, port 3310)
- **Read Model**: Same database, different tables
  - `products_write`: Write model
  - `products_read`: Read model

### Event Publishing

- Uses Spring's `ApplicationEventPublisher`
- In-memory events (for simplicity)
- In production, use message broker (Project 5)

## 🐛 Troubleshooting

### Lỗi: Read model không sync

**Giải pháp:**
1. Kiểm tra event handlers có được register không
2. Kiểm tra logs để xem events có được publish không
3. Kiểm tra read model có được update không

### Lỗi: Eventual consistency issue

**Giải pháp:**
1. Accept eventual consistency (within milliseconds)
2. Implement read-after-write consistency (read from write model after write)
3. Use message broker với guaranteed delivery (Project 5-6)

### Lỗi: Read model stale

**Giải pháp:**
1. Check event processing
2. Implement retry mechanism
3. Use message broker với persistence (Project 5-6)

## 📚 Next Steps

Sau khi hiểu Project 4:
- **Project 5**: Event-Driven Microservices - Async communication với message broker
- **Project 6**: Transactional Outbox Pattern - Reliable event publishing
- **Project 7**: Event Sourcing Pattern - Events as source of truth
- **Project 8**: Saga Pattern - Distributed transactions

## 🔗 Related Patterns

- **Database-per-Service** (Project 1): Mỗi service có DB riêng
- **API Composition** (Project 2): Aggregate data real-time
- **Materialized View** (Project 3): Pre-compute data
- **Event-Driven** (Project 5): Async communication
- **Event Sourcing** (Project 7): Events as source of truth

## 💡 Best Practices

1. **Clear Separation**: Rõ ràng giữa Command và Query sides
2. **Event Design**: Design events tốt để sync read model
3. **Idempotency**: Event handlers phải idempotent
4. **Monitoring**: Monitor sync lag giữa write và read models
5. **Error Handling**: Handle events errors gracefully

## 🎯 Real-world Example

**E-commerce Platform:**
- **Command Side**: Product catalog management (admin)
- **Query Side**: Product search, filtering, display (customer-facing)

**Benefits:**
- Admin có thể update products (write optimized)
- Customers có thể search/filter nhanh (read optimized)
- Scale read/write độc lập
- Denormalized read model cho search tốt hơn
