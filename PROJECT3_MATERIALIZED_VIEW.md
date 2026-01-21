# 📊 Project 3: Materialized View Pattern

## 🎯 Mục tiêu

Project 3 minh họa **Materialized View Pattern** - một pattern để pre-compute data từ nhiều sources và lưu vào database, giúp tối ưu read operations và giảm latency.

## 📋 Kiến trúc

```
┌─────────────────────────────────────┐
│   Sales Report Service              │ (Port 8085)
│   (Materialized View)               │
│   ┌──────────────────────────────┐  │
│   │  Materialized View DB        │  │
│   │  (Pre-computed data)         │  │
│   │  - sales_reports             │  │
│   │  - daily_sales_summary       │  │
│   └──────────────────────────────┘  │
└─────────────┬───────────────────────┘
              │
      Sync (Periodic/Event-driven)
              │
    ┌─────────┴────────┬──────────────┐
    │                  │              │
    ▼                  ▼              ▼
┌─────────┐   ┌────────────┐   ┌─────────┐
│  User   │   │  Product   │   │  Order  │
│ Service │   │  Service   │   │ Service │
│ :8081   │   │  :8082     │   │  :8083  │
└─────────┘   └────────────┘   └─────────┘
```

## 🔍 Materialized View Pattern là gì?

**Materialized View Pattern** là cách lưu trữ pre-computed (đã tính toán trước) data từ nhiều sources vào một nơi, giúp read operations cực kỳ nhanh.

### Đặc điểm:
- ✅ **Pre-computed**: Data được tính toán và lưu trước
- ✅ **Fast Reads**: Query trực tiếp từ materialized view - rất nhanh!
- ✅ **Periodic Sync**: Update materialized view định kỳ hoặc event-driven
- ✅ **Optimized Queries**: Có thể index và optimize cho specific queries

### Ưu điểm:
- ✅ **Low Latency**: Read operations cực kỳ nhanh (không cần gọi nhiều services)
- ✅ **Reduced Load**: Giảm tải cho source services
- ✅ **Complex Aggregations**: Có thể tính toán các aggregation phức tạp
- ✅ **Scalable**: Dễ scale read operations

### Nhược điểm:
- ❌ **Stale Data**: Data có thể không real-time (eventual consistency)
- ❌ **Storage**: Cần storage để lưu materialized view
- ❌ **Sync Complexity**: Cần mechanism để sync data
- ❌ **Storage Cost**: Tốn storage hơn

## 🏗️ Cấu trúc Project 3

### Sales Report Service

Service này lưu trữ **pre-computed sales data**:

1. **Materialized Views:**
   - `sales_reports`: Chi tiết bán hàng theo ngày, sản phẩm, user
   - `daily_sales_summary`: Tổng hợp bán hàng theo ngày

2. **Sync Mechanism:**
   - Scheduled job: Sync mỗi 5 phút
   - Manual trigger: API endpoint để sync thủ công

3. **Read Operations:**
   - Query trực tiếp từ materialized view
   - Rất nhanh vì không cần gọi nhiều services

### Components

#### 1. Entities (Materialized Views)

**SalesReportEntity**: Chi tiết bán hàng
```java
- reportDate: Ngày báo cáo
- productId, productName: Thông tin sản phẩm
- userId, userName: Thông tin user
- quantitySold: Số lượng bán
- totalRevenue: Doanh thu
- averagePrice: Giá trung bình
```

**DailySalesSummary**: Tổng hợp theo ngày
```java
- reportDate: Ngày báo cáo
- totalOrders: Tổng số orders
- totalItemsSold: Tổng số items bán
- totalRevenue: Tổng doanh thu
- uniqueCustomers: Số khách hàng unique
- uniqueProducts: Số sản phẩm unique
```

#### 2. Sync Service

`MaterializedViewSyncService`:
- Fetch orders từ Order Service
- Fetch user info từ User Service
- Fetch product info từ Product Service
- Compose và save vào materialized view
- Scheduled job chạy mỗi 5 phút

#### 3. Read Service

`SalesReportService`:
- Query từ materialized view
- Rất nhanh vì không cần gọi các services khác
- Hỗ trợ nhiều queries khác nhau

## 🚀 Cách chạy

### Bước 1: Khởi động Databases

```bash
docker-compose up -d
```

Sẽ có thêm database `sales-report-db` (port 3309)

### Bước 2: Chạy các services

Đảm bảo các services từ Project 1-2 đang chạy:
- User Service (8081)
- Product Service (8082)
- Order Service (8083)
- API Gateway (8080)

### Bước 3: Chạy Sales Report Service

```bash
cd sales-report-service
mvn spring-boot:run
```

### Bước 4: Sync Materialized View

#### Manual Sync:
```bash
curl -X POST http://localhost:8080/api/sales-reports/sync
```

#### Auto Sync:
Service tự động sync mỗi 5 phút (scheduled job)

## 📡 API Endpoints

### 1. Sync Materialized View

```bash
curl -X POST http://localhost:8080/api/sales-reports/sync
```

### 2. Get Sales Report by Date

```bash
curl http://localhost:8080/api/sales-reports/date/2024-01-15
```

**Response:**
```json
[
  {
    "id": 1,
    "reportDate": "2024-01-15",
    "productId": 1,
    "productName": "Laptop Gaming",
    "userId": 1,
    "userName": "Nguyen Van A",
    "quantitySold": 2,
    "totalRevenue": 30000000,
    "averagePrice": 15000000
  }
]
```

### 3. Get Daily Sales Summary

```bash
curl http://localhost:8080/api/sales-reports/daily-summary/2024-01-15
```

**Response:**
```json
{
  "id": 1,
  "reportDate": "2024-01-15",
  "totalOrders": 10,
  "totalItemsSold": 25,
  "totalRevenue": 150000000,
  "uniqueCustomers": 8,
  "uniqueProducts": 5
}
```

### 4. Get Sales Report by Date Range

```bash
curl "http://localhost:8080/api/sales-reports/range?startDate=2024-01-01&endDate=2024-01-31"
```

### 5. Get Daily Summaries

```bash
curl "http://localhost:8080/api/sales-reports/daily-summaries?startDate=2024-01-01&endDate=2024-01-31"
```

### 6. Get Top Products by Revenue

```bash
curl "http://localhost:8080/api/sales-reports/top-products?startDate=2024-01-01&endDate=2024-01-31"
```

### 7. Get Sales Report by Product

```bash
curl http://localhost:8080/api/sales-reports/product/1
```

### 8. Get Sales Report by User

```bash
curl http://localhost:8080/api/sales-reports/user/1
```

## 📊 Flow Diagram

### Sync Flow (Write)

```
Scheduled Job / Manual Trigger
         ↓
MaterializedViewSyncService
         ↓
    ┌────┴────┬──────────┬─────────┐
    │         │          │         │
    ▼         ▼          ▼         ▼
Order    User      Product    Compose
Service  Service   Service    Data
         ↓         ↓          ↓
    ┌─────────────┴──────────┘
    ↓
Save to Materialized View DB
- sales_reports
- daily_sales_summary
```

### Read Flow (Query)

```
Client Request
    ↓
Sales Report Service
    ↓
Query Materialized View DB
    ↓
Return Response (Very Fast!)
```

**So sánh với API Composition:**

| Approach | Latency | Services Called |
|----------|---------|-----------------|
| **API Composition** | High (N+2 calls) | Order + User + N Products |
| **Materialized View** | Low (1 DB query) | 0 (pre-computed) |

## ⚡ Performance Comparison

### API Composition Pattern (Project 2)
```
Get Order History:
- Call Order Service: ~100ms
- Call User Service: ~100ms
- Call Product Service (N times): ~100ms * N
Total: ~100ms + 100ms + (100ms * N) = 300ms+ (N=2 items)
```

### Materialized View Pattern (Project 3)
```
Get Sales Report:
- Query Materialized View DB: ~10ms
Total: ~10ms

Performance Improvement: 30x faster! 🚀
```

## 🎓 Điểm học được

1. **Materialized View**: Pre-compute data để tối ưu reads
2. **Scheduled Jobs**: Sync data định kỳ
3. **Performance Optimization**: Trade-off giữa real-time vs performance
4. **Eventual Consistency**: Data có thể stale một chút nhưng rất nhanh

## ⚠️ Limitations & Trade-offs

### 1. Stale Data
- Data không real-time (có thể delay 5 phút)
- **Solution**: Giảm sync interval hoặc event-driven sync

### 2. Storage
- Cần storage để lưu materialized view
- **Solution**: Archive old data

### 3. Sync Complexity
- Cần mechanism để sync data
- **Solution**: Event-driven sync (Project sau)

### 4. Consistency
- Eventual consistency, không phải strong consistency
- **Solution**: Acceptable cho read-heavy workloads

## 🔄 So sánh với các Patterns khác

| Pattern | Latency | Real-time | Complexity |
|---------|---------|-----------|------------|
| **API Composition** | High | Yes | Low |
| **Materialized View** | Low | No (stale) | Medium |
| **CQRS** | Low | Yes (with events) | High |
| **Event Sourcing** | Low | Yes | Very High |

## 📚 Use Cases

**Materialized View Pattern phù hợp khi:**
- ✅ Read-heavy workloads
- ✅ Complex aggregations
- ✅ Có thể chấp nhận stale data
- ✅ Cần performance cao cho reads
- ✅ Reporting/analytics use cases

**Không phù hợp khi:**
- ❌ Cần real-time data chính xác
- ❌ Write-heavy workloads
- ❌ Không thể chấp nhận stale data

## 🔧 Configuration

### Sync Interval

Mặc định: 5 phút (300000ms)

Có thể thay đổi trong `MaterializedViewSyncService.java`:
```java
@Scheduled(fixedRate = 300000) // 5 minutes
```

### Database

- Database: `salesreportdb` (MySQL)
- Port: 3309
- Auto-created khi service start

## 🐛 Troubleshooting

### Lỗi: Materialized view empty

**Giải pháp:**
1. Manual sync: `POST /api/sales-reports/sync`
2. Đảm bảo có orders trong Order Service
3. Kiểm tra logs của sync service

### Lỗi: Stale data

**Giải pháp:**
1. Giảm sync interval
2. Manual trigger sync
3. Implement event-driven sync (Project sau)

### Lỗi: Slow sync

**Giải pháp:**
1. Optimize queries trong source services
2. Implement batch processing
3. Consider async processing

## 📚 Next Steps

Sau khi hiểu Project 3:
- **Project 4**: CQRS Pattern - Separate read/write models
- **Project 5**: Event-Driven - Async communication với message broker
- **Project 6**: Transactional Outbox - Reliable event publishing

## 🔗 Related Patterns

- **Database-per-Service** (Project 1): Mỗi service có DB riêng
- **API Composition** (Project 2): Aggregate data real-time
- **CQRS** (Project 4): Separate read/write models

## 💡 Best Practices

1. **Indexes**: Add indexes cho columns thường query
2. **Partitioning**: Partition theo date cho large datasets
3. **Archive**: Archive old data để giảm storage
4. **Monitoring**: Monitor sync status và latency
5. **Cache**: Combine với caching layer để tăng performance hơn nữa
