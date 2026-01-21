# 🚀 Quick Start Guide

## Yêu cầu hệ thống

- **Java 17+** (JDK)
- **Maven 3.8+**
- **Docker & Docker Compose**
- **IDE** (IntelliJ IDEA, Eclipse, VS Code) - Tùy chọn

## Cài đặt nhanh (3 bước)

### Bước 1: Khởi động Databases

```bash
docker-compose up -d
```

Đợi vài giây để databases khởi động hoàn toàn. Kiểm tra:

```bash
docker ps
```

Bạn sẽ thấy 3 containers MySQL đang chạy.

### Bước 2: Build Project

```bash
mvn clean install
```

### Bước 3: Chạy Services

Mở 4 terminals và chạy từng service:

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

### Hoặc chạy bằng IDE

1. Import project vào IDE (IntelliJ IDEA, Eclipse, VS Code với Java extensions)
2. Mở từng module:
   - `user-service/src/main/java/com/ecommerce/user/UserServiceApplication.java`
   - `product-service/src/main/java/com/ecommerce/product/ProductServiceApplication.java`
   - `order-service/src/main/java/com/ecommerce/order/OrderServiceApplication.java`
   - `api-gateway/src/main/java/com/ecommerce/gateway/ApiGatewayApplication.java`
3. Run từng class với `Run` command

## Kiểm tra Services đang chạy

Sau khi tất cả services khởi động, bạn có thể test:

### 1. Test User Service
```bash
curl http://localhost:8081/users
```

### 2. Test Product Service
```bash
curl http://localhost:8082/products
```

### 3. Test Order Service
```bash
curl http://localhost:8083/orders
```

### 4. Test qua API Gateway
```bash
curl http://localhost:8080/api/users
```

## Tạo dữ liệu mẫu

### Tạo User
```bash
curl -X POST http://localhost:8080/api/users \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Nguyen Van A",
    "email": "nguyenvana@example.com",
    "address": "123 Main St"
  }'
```

### Tạo Product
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

### Tạo Order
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

## Ports của các Services

| Service | Port | Database Port |
|---------|------|---------------|
| API Gateway | 8080 | - |
| User Service | 8081 | 3306 |
| Product Service | 8082 | 3307 |
| Order Service | 8083 | 3308 |


## Kiến trúc đơn giản

```
Client Request
     ↓
API Gateway (8080)
     ↓
┌────┴────┬──────────┬─────────┐
│         │          │         │
User    Product    Order   (Services)
(8081)   (8082)    (8083)
     ↓         ↓          ↓
User DB   Product DB  Order DB
(3306)    (3307)     (3308)
```

## Next Steps

Sau khi project chạy thành công:
1. Đọc `LEARNING_GUIDE.md` để hiểu lộ trình học
2. Đọc `README.md` để hiểu chi tiết về project
3. Thử nghiệm với các API endpoints
4. Xem code để hiểu cách Database-per-Service pattern hoạt động

## Hỗ trợ

Nếu gặp vấn đề:
1. Kiểm tra logs của từng service
2. Kiểm tra database connections
3. Đảm bảo tất cả services đã khởi động
4. Kiểm tra network/firewall không block ports
