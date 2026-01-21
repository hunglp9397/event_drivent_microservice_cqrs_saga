# 📦 Project 2: API Composition Pattern

## 🎯 Mục tiêu

Project 2 minh họa **API Composition Pattern** - một pattern quan trọng trong microservices architecture để aggregate data từ nhiều services thành một response đầy đủ.

## 📋 Kiến trúc

```
┌─────────────────────────────────────┐
│      Order History Service          │ (Port 8084)
│      (API Composition Layer)        │
└────────────┬────────────────────────┘
             │
    ┌────────┴────────┬──────────────┐
    │                 │              │
    ▼                 ▼              ▼
┌─────────┐   ┌────────────┐   ┌─────────┐
│  User   │   │  Product   │   │  Order  │
│ Service │   │  Service   │   │ Service │
│ :8081   │   │  :8082     │   │  :8083  │
└─────────┘   └────────────┘   └─────────┘
```

## 🔍 API Composition Pattern là gì?

**API Composition Pattern** là cách aggregate data từ nhiều microservices thông qua API calls (HTTP) để tạo ra một response đầy đủ cho client.

### Đặc điểm:
- ✅ Một service (composer) gọi nhiều services khác
- ✅ Aggregates data từ nhiều sources
- ✅ Trả về response đầy đủ, đã compose
- ✅ Sử dụng synchronous HTTP calls (Feign Client, RestTemplate, WebClient)

### Ưu điểm:
- ✅ Không cần infrastructure phức tạp (message broker)
- ✅ Dễ implement và debug
- ✅ Đơn giản hơn các patterns nâng cao

### Nhược điểm:
- ❌ Network latency cao (nhiều HTTP calls)
- ❌ Performance không tối ưu (sequential calls)
- ❌ Nếu một service down, toàn bộ composition fail
- ❌ Khó scale khi có nhiều services

## 🏗️ Cấu trúc Project 2

### Order History Service

Service mới này:
1. **Gọi Order Service** để lấy order details
2. **Gọi User Service** để lấy user information
3. **Gọi Product Service** để lấy product details cho mỗi item
4. **Compose** tất cả data lại thành response đầy đủ

### Components

#### 1. Feign Clients
Sử dụng **Spring Cloud OpenFeign** để gọi các services:

```java
@FeignClient(name = "user-service", url = "http://localhost:8081")
public interface UserServiceClient {
    @GetMapping("/users/{id}")
    UserDTO getUserById(@PathVariable("id") Long id);
}
```

#### 2. DTOs
- `OrderHistoryDTO`: Response đầy đủ với user info và product details
- `OrderHistoryItemDTO`: Order item với product details
- `UserDTO`, `ProductDTO`, `OrderDTO`: DTOs để map response từ services

#### 3. Service Layer
`OrderHistoryService` chứa logic composition:
- `getOrderHistory(Long orderId)`: Compose single order
- `getUserOrderHistory(Long userId)`: Compose multiple orders for a user

## 🚀 Cách chạy

### Bước 1: Đảm bảo các services đã chạy
- ✅ User Service (port 8081)
- ✅ Product Service (port 8082)
- ✅ Order Service (port 8083)
- ✅ API Gateway (port 8080)

### Bước 2: Chạy Order History Service

```bash
cd order-history-service
mvn spring-boot:run
```

Hoặc trong IDE, run `OrderHistoryServiceApplication.java`

### Bước 3: Test API

#### Lấy order history chi tiết:

```bash
curl http://localhost:8080/api/order-history/1
```

**Response mẫu:**
```json
{
  "orderId": 1,
  "orderDate": "2024-01-15T10:30:00",
  "status": "CONFIRMED",
  "totalAmount": 30000000,
  "userInfo": {
    "userId": 1,
    "userName": "Nguyen Van A",
    "userEmail": "nguyenvana@example.com",
    "userAddress": "123 Main St"
  },
  "items": [
    {
      "id": 1,
      "productId": 1,
      "productName": "Laptop Gaming",
      "productDescription": "High performance gaming laptop",
      "quantity": 2,
      "unitPrice": 15000000,
      "subtotal": 30000000
    }
  ]
}
```

#### Lấy order history của user:

```bash
curl http://localhost:8080/api/order-history/user/1
```

**Response:** List of `OrderHistoryDTO`

## 📊 Flow Diagram

### Single Order History Flow

```
Client Request
    ↓
API Gateway (8080)
    ↓
Order History Service (8084)
    ↓
┌───────────┬──────────┬────────────┐
│           │          │            │
▼           ▼          ▼            ▼
Order      User      Product    Product
Service   Service    Service    Service
(1 call)  (1 call)   (N calls)  (for each item)
    ↓           ↓          ↓
    └───────────┴──────────┘
                ↓
        Compose Data
                ↓
    Return OrderHistoryDTO
```

### Multiple Orders Flow

```
Order History Service
    ↓
Order Service (get all orders for user)
    ↓ (1 order with 3 items = 1 + 3 calls)
User Service (1 call - get once)
Product Service (N calls - for each item in each order)
    ↓
Compose all orders
    ↓
Return List<OrderHistoryDTO>
```

## 🔍 Code Example

### OrderHistoryService.java

```java
public OrderHistoryDTO getOrderHistory(Long orderId) {
    // 1. Get order from Order Service
    OrderDTO order = orderServiceClient.getOrderById(orderId);
    
    // 2. Get user from User Service
    UserDTO user = userServiceClient.getUserById(order.getUserId());
    
    // 3. For each item, get product from Product Service
    List<OrderHistoryItemDTO> items = order.getItems().stream()
        .map(orderItem -> {
            ProductDTO product = productServiceClient.getProductById(orderItem.getProductId());
            // Compose item with product details
            return composeItem(orderItem, product);
        })
        .collect(Collectors.toList());
    
    // 4. Compose final response
    return composeOrderHistory(order, user, items);
}
```

## ⚠️ Limitations của Pattern này

### 1. Network Latency
- Mỗi API call có latency
- Với N items trong order, cần N+2 calls (1 order + 1 user + N products)
- Solution: Có thể optimize bằng parallel calls (CompletableFuture)

### 2. Error Handling
- Nếu một service fail, toàn bộ composition fail
- Solution: Circuit breaker pattern (Project sau)

### 3. Performance
- Sequential calls chậm
- Solution: Parallel calls hoặc caching

### 4. Scalability
- Khi có nhiều services, composition service trở thành bottleneck
- Solution: Materialized View Pattern (Project 3)

## 🎓 Điểm học được

1. **API Composition**: Cách aggregate data từ nhiều services
2. **Feign Client**: Cách sử dụng Spring Cloud OpenFeign
3. **Service Communication**: Sync communication giữa services
4. **DTO Mapping**: Map responses từ services thành response đầy đủ

## 🔄 So sánh với các Patterns khác

| Pattern | Data Source | Latency | Complexity |
|---------|------------|---------|------------|
| **API Composition** | Real-time API calls | High | Low |
| **Materialized View** | Pre-computed cache | Low | Medium |
| **CQRS** | Separate read model | Low | High |
| **Event-Driven** | Event stream | Medium | High |

## 📚 Next Steps

Sau khi hiểu Project 2:
- **Project 3**: Materialized View Pattern - Pre-compute data để giảm latency
- **Project 4**: CQRS Pattern - Separate read/write models
- **Project 5**: Event-Driven - Async communication với message broker

## 🔗 Related Patterns

- **Database-per-Service** (Project 1): Mỗi service có DB riêng
- **Materialized View** (Project 3): Pre-compute data để optimize reads
- **CQRS** (Project 4): Separate read/write models

## 📝 Best Practices

1. **Error Handling**: Implement proper error handling cho mỗi API call
2. **Timeout**: Set timeout cho Feign clients
3. **Circuit Breaker**: Implement circuit breaker để avoid cascading failures
4. **Caching**: Cache static data (products, users) để giảm API calls
5. **Parallel Calls**: Sử dụng CompletableFuture để parallelize calls

## 🐛 Troubleshooting

### Lỗi: Service không connect được
- Kiểm tra các services đã chạy chưa
- Kiểm tra URLs trong Feign clients

### Lỗi: Timeout
- Tăng timeout trong `application.yml`
- Kiểm tra network latency

### Lỗi: Data mismatch
- Kiểm tra DTOs match với response từ services
- Kiểm tra JSON deserialization
