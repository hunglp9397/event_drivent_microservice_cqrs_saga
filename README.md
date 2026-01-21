# Event-Driven Microservices Learning Project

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
- **Project 2:** API Composition Pattern - Aggregate data hiệu quả hơn
- **Project 3:** Materialized View Pattern - Tối ưu read operations
- **Project 4:** CQRS Pattern - Tách read/write models
- Và các patterns nâng cao hơn...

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
