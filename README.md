# Event-Driven Microservices Learning Project

## 📚 Projects Overview

### Project 1: Database-per-Service Pattern ✅
### Project 2: API Composition Pattern ✅
### Project 3: Materialized View Pattern ✅
### Project 4: CQRS Pattern ✅ (NEW!)
### Project 5: Event-Driven (Kafka) ✅
### Project 6: Transactional Outbox ✅
### Project 7: Event Sourcing ✅ (NEW!)
### Project 8: Saga Pattern (coming soon)

---

## 🎯 Project 1: Database-per-Service Pattern

Đây là project đầu tiên trong lộ trình học Event-Driven Microservices patterns. Project này minh họa **Database-per-Service Pattern** - mỗi microservice có database riêng, độc lập với nhau.

### 📋 Kiến trúc

```
┌─────────────────┐
│  API Gateway    │ (Port 8080)
└────────┬────────┘
         │
    ┌────┴────┬──────────┬─────────┐
    │         │          │         │
┌───▼───┐ ┌──▼───┐  ┌───▼───┐
│ User  │ │Product│  │ Order │
│Service│ │Service│  │Service│
│:8081  │ │:8082  │  │:8083  │
└───┬───┘ └───┬──┘  └───┬───┘
    │         │          │
┌───▼───┐ ┌──▼───┐  ┌───▼───┐
│User DB│ │ProdDB│  │OrderDB│
│:3306  │ │:3307 │  │:3308  │
└───────┘ └──────┘  └───────┘
```

### 🔧 Tech Stack

- **Java 17**
- **Spring Boot 3.2.0**
- **Spring Cloud Gateway** (API Gateway)
- **Spring Data JPA**
- **MySQL 8.0** (3 databases riêng biệt)
- **Maven** (Multi-module project)
- **Docker & Docker Compose**

### 📁 Cấu trúc Project

```
event-driven-microservices/
├── api-gateway/          # API Gateway service
├── user-service/         # User management service
├── product-service/      # Product management service
├── order-service/        # Order management service
├── common/               # Shared models và utilities
├── docker-compose.yml    # Docker Compose cho databases
├── pom.xml              # Parent POM
└── README.md            # Hướng dẫn này
```

### 🚀 Cách chạy Project

#### Bước 1: Khởi động Databases

Chạy Docker Compose để khởi động 3 MySQL databases:

```bash
docker-compose up -d
```

Kiểm tra databases đã chạy:

```bash
docker ps
```

Bạn sẽ thấy 3 containers:
- `user-db` (port 3306)
- `product-db` (port 3307)
- `order-db` (port 3308)

#### Bước 2: Build Project

```bash
mvn clean install
```

#### Bước 3: Chạy các Services

Chạy từng service trong terminal riêng hoặc sử dụng IDE:

**Terminal 1 - User Service:**
```bash
cd user-service
mvn spring-boot:run
```

**Terminal 2 - Product Service:**
```bash
cd product-service
mvn spring-boot:run
```

**Terminal 3 - Order Service:**
```bash
cd order-service
mvn spring-boot:run
```

**Terminal 4 - API Gateway:**
```bash
cd api-gateway
mvn spring-boot:run
```

### 📡 API Endpoints

Tất cả requests đều đi qua API Gateway tại `http://localhost:8080`

#### User Service

- `POST /api/users` - Tạo user mới
  ```json
  {
    "name": "Nguyen Van A",
    "email": "nguyenvana@example.com",
    "address": "123 Main St"
  }
  ```

- `GET /api/users/{id}` - Lấy user theo ID
- `GET /api/users` - Lấy tất cả users
- `PUT /api/users/{id}` - Cập nhật user
- `DELETE /api/users/{id}` - Xóa user

#### Product Service

- `POST /api/products` - Tạo product mới
  ```json
  {
    "name": "Laptop",
    "description": "Gaming Laptop",
    "price": 15000000,
    "stockQuantity": 10
  }
  ```

- `GET /api/products/{id}` - Lấy product theo ID
- `GET /api/products` - Lấy tất cả products
- `PUT /api/products/{id}` - Cập nhật product
- `DELETE /api/products/{id}` - Xóa product

#### Order Service

- `POST /api/orders` - Tạo order mới
  ```json
  {
    "userId": 1,
    "items": [
      {
        "productId": 1,
        "quantity": 2
      }
    ]
  }
  ```

- `GET /api/orders/{id}` - Lấy order theo ID
- `GET /api/orders/user/{userId}` - Lấy orders của user
- `GET /api/orders` - Lấy tất cả orders

### 🧪 Test API với cURL

#### 1. Tạo User
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Nguyen Van A",
    "email": "nguyenvana@example.com",
    "address": "123 Main St"
  }'
```

#### 2. Tạo Product
```bash
curl -X POST http://localhost:8080/api/products \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Laptop Gaming",
    "description": "High performance gaming laptop",
    "price": 15000000,
    "stockQuantity": 10
  }'
```

#### 3. Tạo Order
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

#### 4. Lấy Order theo ID
```bash
curl http://localhost:8080/api/orders/1
```

### 🎓 Điểm học được từ Project này

1. **Database-per-Service Pattern:**
   - Mỗi service có database riêng
   - Services độc lập về dữ liệu
   - Không có shared database

2. **API Gateway:**
   - Single entry point cho tất cả services
   - Route requests đến đúng service
   - Strip prefix để forward request

3. **Service Communication:**
   - Order Service gọi User Service và Product Service qua HTTP
   - Sync communication (blocking)

### ⚠️ Limitations của Pattern này

1. **Distributed Transactions:** Khó quản lý transaction phân tán
2. **Data Consistency:** Eventual consistency giữa services
3. **Network Latency:** Nhiều HTTP calls có thể chậm
4. **Tight Coupling:** Order Service phụ thuộc User/Product Services

### 🔄 Next Steps

Sau khi hiểu rõ project này, bạn sẽ học:
- ✅ **Project 2:** API Composition Pattern - Aggregate data hiệu quả hơn (ĐÃ CÓ!)
- **Project 3:** Materialized View Pattern - Tối ưu read operations
- **Project 4:** CQRS Pattern - Tách read/write models
- Và các patterns nâng cao hơn...

---

## 🎯 Project 2: API Composition Pattern

### 📋 Tổng quan

Project 2 minh họa **API Composition Pattern** - aggregate data từ nhiều services (User, Product, Order) thành một response đầy đủ.

### 🏗️ Kiến trúc

- **Order History Service** (Port 8084): Service compose data từ 3 services khác
- Sử dụng **Spring Cloud OpenFeign** để gọi các services
- Aggregate data từ User, Product, Order services

### 🚀 Cách chạy Project 2

1. **Chạy các services từ Project 1:**
   ```bash
   # User Service (8081)
   cd user-service && mvn spring-boot:run
   
   # Product Service (8082)
   cd product-service && mvn spring-boot:run
   
   # Order Service (8083)
   cd order-service && mvn spring-boot:run
   
   # API Gateway (8080)
   cd api-gateway && mvn spring-boot:run
   ```

2. **Chạy Order History Service:**
   ```bash
   cd order-history-service
   mvn spring-boot:run
   ```

### 📡 API Endpoints

#### Get Order History (Composed)
```bash
curl http://localhost:8080/api/order-history/1
```

**Response:** Order với user info và product details đầy đủ

#### Get User Order History
```bash
curl http://localhost:8080/api/order-history/user/1
```

**Response:** List of orders với user và product details

### 🎓 Điểm học được

1. **API Composition**: Aggregate data từ nhiều services
2. **Feign Client**: Sử dụng Spring Cloud OpenFeign
3. **Service Communication**: Sync communication giữa services
4. **DTO Composition**: Compose responses từ nhiều sources

### ⚠️ Limitations

- **Network Latency**: Nhiều HTTP calls có thể chậm
- **Error Propagation**: Nếu 1 service fail, composition fail
- **Performance**: Sequential calls không tối ưu

### 📚 Tài liệu chi tiết

Xem `PROJECT2_API_COMPOSITION.md` để hiểu chi tiết về API Composition Pattern.

---

## 🎯 Project 3: Materialized View Pattern

### 📋 Tổng quan

Project 3 minh họa **Materialized View Pattern** - pre-compute data từ nhiều services và lưu vào database để tối ưu read operations và giảm latency.

### 🏗️ Kiến trúc

- **Sales Report Service** (Port 8085): Service lưu trữ pre-computed sales data
- **Materialized View Database** (Port 3309): MySQL database chứa pre-computed data
- **Scheduled Sync**: Tự động sync data mỗi 5 phút
- **Fast Reads**: Query trực tiếp từ materialized view - rất nhanh!

### 🚀 Cách chạy Project 3

1. **Khởi động databases:**
   ```bash
   docker-compose up -d
   ```
   Sẽ có thêm database `sales-report-db` (port 3309)

2. **Chạy các services từ Project 1-2:**
   - User Service (8081)
   - Product Service (8082)
   - Order Service (8083)
   - API Gateway (8080)

3. **Chạy Sales Report Service:**
   ```bash
   cd sales-report-service
   mvn spring-boot:run
   ```

4. **Sync Materialized View:**
   ```bash
   # Manual sync
   curl -X POST http://localhost:8080/api/sales-reports/sync
   
   # Auto sync mỗi 5 phút (scheduled job)
   ```

### 📡 API Endpoints

#### Sync Materialized View
```bash
curl -X POST http://localhost:8080/api/sales-reports/sync
```

#### Get Sales Report by Date
```bash
curl http://localhost:8080/api/sales-reports/date/2024-01-15
```

#### Get Daily Sales Summary
```bash
curl http://localhost:8080/api/sales-reports/daily-summary/2024-01-15
```

#### Get Top Products by Revenue
```bash
curl "http://localhost:8080/api/sales-reports/top-products?startDate=2024-01-01&endDate=2024-01-31"
```

### 🎓 Điểm học được

1. **Materialized View**: Pre-compute data để tối ưu reads
2. **Scheduled Jobs**: Sync data định kỳ
3. **Performance Optimization**: Trade-off giữa real-time vs performance
4. **Eventual Consistency**: Data có thể stale nhưng rất nhanh

### ⚡ Performance

**So sánh với API Composition:**
- **API Composition**: ~300ms+ (N+2 HTTP calls)
- **Materialized View**: ~10ms (1 DB query)
- **Performance Improvement**: 30x faster! 🚀

### ⚠️ Trade-offs

- ✅ **Fast Reads**: Cực kỳ nhanh
- ✅ **Reduced Load**: Giảm tải cho source services
- ❌ **Stale Data**: Data có thể không real-time (delay 5 phút)
- ❌ **Storage**: Cần storage để lưu materialized view

### 📚 Tài liệu chi tiết

Xem `PROJECT3_MATERIALIZED_VIEW.md` để hiểu chi tiết về Materialized View Pattern.

---

## 🎯 Project 4: CQRS Pattern

### 📋 Tổng quan

Project 4 minh họa **CQRS Pattern (Command Query Responsibility Segregation)** - tách riêng Command (write) và Query (read) models để tối ưu từng operation riêng biệt.

### 🏗️ Kiến trúc

- **Product CQRS Service** (Port 8086): Service với separate Command và Query sides
- **Write Model**: Normalized model, source of truth, optimized for writes
- **Read Model**: Denormalized model, optimized for reads với indexes
- **Event Sync**: Events để sync write model changes -> read model

### 🚀 Cách chạy Project 4

1. **Khởi động databases:**
   ```bash
   docker-compose up -d
   ```
   Sẽ có thêm database `product-cqrs-db` (port 3310)

2. **Chạy Product CQRS Service:**
   ```bash
   cd product-cqrs-service
   mvn spring-boot:run
   ```

### 📡 API Endpoints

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

### 🎓 Điểm học được

1. **CQRS Pattern**: Tách riêng Command và Query models
2. **Event-Driven Sync**: Dùng events để sync write -> read
3. **Model Optimization**: Mỗi model optimized cho mục đích riêng
4. **Eventual Consistency**: Read model có thể stale một chút nhưng performance tốt hơn

### ⚡ Performance Benefits

- ✅ **Optimized Reads**: Read model có indexes và denormalized fields
- ✅ **Optimized Writes**: Write model simple và normalized
- ✅ **Independent Scale**: Scale read/write độc lập
- ✅ **Flexibility**: Có thể thay đổi read model không ảnh hưởng write

### ⚠️ Trade-offs

- ✅ **Better Performance**: Reads và writes đều optimized
- ✅ **Independent Scaling**: Scale độc lập
- ❌ **Complexity**: Tăng complexity (2 models, events)
- ❌ **Eventual Consistency**: Read model có thể stale

### 📚 Tài liệu chi tiết

Xem `PROJECT4_CQRS.md` để hiểu chi tiết về CQRS Pattern.

### 📚 Tài liệu tham khảo

Xem file `LEARNING_GUIDE.md` để biết lộ trình học chi tiết.

### 🐛 Troubleshooting

**Lỗi kết nối database:**
- Kiểm tra Docker containers đang chạy: `docker ps`
- Kiểm tra logs: `docker-compose logs`
- Đảm bảo ports không bị conflict

**Lỗi service không start:**
- Kiểm tra Java version: `java -version` (cần Java 17+)
- Kiểm tra Maven version: `mvn -version`
- Build lại project: `mvn clean install`

**Lỗi port đã được sử dụng:**
- Thay đổi port trong `application.yml` của service tương ứng
- Hoặc stop service đang chiếm port

### 📝 Notes

- Trong project này, Order Service gọi trực tiếp User/Product Services
- Trong thực tế, bạn nên dùng Service Discovery (Eureka, Consul) thay vì hardcode URLs
- Pattern này là nền tảng cho các patterns phức tạp hơn
