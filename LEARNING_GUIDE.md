# Học Event-Driven Microservices & Patterns - Lộ trình từ cơ bản đến nâng cao

## 📚 Tổng quan các Pattern

### 1. **Database-per-Service Pattern** ⭐ (Bắt đầu)
**Độ khó:** Dễ
**Mô tả:** Mỗi microservice có database riêng, không chia sẻ database giữa các services
**Khi nào dùng:** Khi cần độc lập về dữ liệu giữa các service, tăng khả năng scale
**Ưu điểm:** Service độc lập, dễ scale, không ảnh hưởng lẫn nhau
**Nhược điểm:** Khó join data giữa services, cần giải pháp cho transaction phân tán

### 2. **API Composition Pattern** ⭐⭐
**Độ khó:** Trung bình
**Mô tả:** Aggregate data từ nhiều services thông qua API calls tuần tự/song song
**Khi nào dùng:** Khi cần hiển thị data từ nhiều services trong một response
**Ưu điểm:** Đơn giản, không cần infrastructure phức tạp
**Nhược điểm:** Network latency cao, khó maintain khi có nhiều services

### 3. **Materialized View Pattern** ⭐⭐
**Độ khó:** Trung bình
**Mô tả:** Tạo view được pre-computed từ nhiều nguồn dữ liệu, tối ưu cho đọc
**Khi nào dùng:** Khi có nhiều query phức tạp, cần performance cao cho read operations
**Ưu điểm:** Query nhanh, giảm tải cho source services
**Nhược điểm:** Data có thể stale, cần sync logic

### 4. **Command Query Responsibility Segregation (CQRS)** ⭐⭐⭐
**Độ khó:** Trung bình - Khó
**Mô tả:** Tách riêng Command (write) và Query (read) models, có thể có databases riêng
**Khi nào dùng:** Khi read/write patterns khác nhau, cần scale độc lập
**Ưu điểm:** Scale read/write độc lập, optimize từng model riêng
**Nhược điểm:** Tăng độ phức tạp, eventual consistency

### 5. **Event-Driven Microservices** ⭐⭐⭐
**Độ khó:** Trung bình - Khó
**Mô tả:** Services giao tiếp qua events (asynchronous), không có tight coupling
**Khi nào dùng:** Khi cần loose coupling, scalability cao, real-time updates
**Ưu điểm:** Loose coupling, scalable, resilient
**Nhược điểm:** Eventual consistency, debug khó hơn, cần message broker

### 6. **Transactional Outbox Pattern** ⭐⭐⭐⭐
**Độ khó:** Khó
**Mô tả:** Đảm bảo events được publish reliably bằng cách lưu vào outbox table trong cùng transaction
**Khi nào dùng:** Khi cần đảm bảo events được publish đúng cách, tránh mất events
**Ưu điểm:** Đảm bảo exactly-once delivery, data consistency
**Nhược điểm:** Tăng độ phức tạp, cần thêm component (outbox processor)

### 7. **Event Sourcing Pattern** ⭐⭐⭐⭐
**Độ khó:** Khó
**Mô tả:** Lưu tất cả events thay vì chỉ lưu current state, state được rebuild từ events
**Khi nào dùng:** Khi cần audit trail, replay history, time travel
**Ưu điểm:** Complete history, audit trail, có thể replay
**Nhược điểm:** Storage lớn, complexity cao, cần snapshot

### 8. **Saga Pattern** ⭐⭐⭐⭐⭐
**Độ khó:** Rất khó
**Mô tả:** Quản lý distributed transactions thông qua một chuỗi local transactions với compensation
**Khi nào dùng:** Khi cần transaction phân tán trên nhiều services
**Ưu điểm:** Không cần 2PC, scalable
**Nhược điểm:** Phức tạp, có thể có inconsistency tạm thời

---

## 🎯 Lộ trình học (Project-based)

### **Project 1: E-Commerce với Database-per-Service** 🛒
**Tech Stack:** Spring Boot, MySQL/PostgreSQL
**Patterns:** Database-per-Service, API Gateway
**Mục tiêu:** 
- Hiểu cách tách services với databases riêng
- Implement API Gateway để route requests
- Services: User Service, Product Service, Order Service

### **Project 2: Thêm API Composition**
**Tech Stack:** Spring Boot, Feign/RestTemplate
**Patterns:** API Composition Pattern
**Mục tiêu:**
- Aggregate data từ nhiều services
- Implement Order History với data từ User, Product, Order services

### **Project 3: Materialized View cho Reporting**
**Tech Stack:** Spring Boot, Redis/MongoDB
**Patterns:** Materialized View Pattern
**Mục tiêu:**
- Tạo materialized view cho sales reports
- Sync data từ source services

### **Project 4: CQRS Implementation**
**Tech Stack:** Spring Boot, Separate Read/Write DBs
**Patterns:** CQRS Pattern
**Mục tiêu:**
- Tách Command và Query handlers
- Separate databases cho read/write
- Event để sync giữa write và read models

### **Project 5: Event-Driven với Message Broker**
**Tech Stack:** Spring Boot, RabbitMQ/Kafka
**Patterns:** Event-Driven Microservices
**Mục tiêu:**
- Publish/subscribe events
- Loose coupling giữa services
- Event handlers

### **Project 6: Transactional Outbox Pattern**
**Tech Stack:** Spring Boot, Database, Message Broker
**Patterns:** Transactional Outbox Pattern
**Mục tiêu:**
- Implement outbox table
- Outbox processor để publish events
- Đảm bảo reliable event publishing

### **Project 7: Event Sourcing**
**Tech Stack:** Spring Boot, Event Store
**Patterns:** Event Sourcing Pattern
**Mục tiêu:**
- Lưu events thay vì state
- Rebuild state từ events
- Event replay

### **Project 8: Saga Pattern cho Distributed Transactions**
**Tech Stack:** Spring Boot, State Machine
**Patterns:** Saga Pattern (Choreography/Orchestration)
**Mục tiêu:**
- Implement Order Processing Saga
- Compensation logic
- Distributed transaction management

---

## 📋 Thứ tự học đề xuất

### Phase 1: Foundation (1-2 tuần)
1. ✅ Project 1: Database-per-Service
2. ✅ Project 2: API Composition

### Phase 2: Read Optimization (1 tuần)
3. ✅ Project 3: Materialized View

### Phase 3: CQRS (1-2 tuần)
4. ✅ Project 4: CQRS

### Phase 4: Event-Driven (1-2 tuần)
5. ✅ Project 5: Event-Driven Microservices
6. ✅ Project 6: Transactional Outbox

### Phase 5: Advanced (2-3 tuần)
7. ✅ Project 7: Event Sourcing
8. ✅ Project 8: Saga Pattern

---

## 🚀 Bắt đầu Project 1: Database-per-Service E-Commerce

### Kiến trúc:
```
┌─────────────────┐
│  API Gateway    │
└────────┬────────┘
         │
    ┌────┴────┬──────────┬─────────┐
    │         │          │         │
┌───▼───┐ ┌──▼───┐  ┌───▼───┐ ┌───▼────┐
│ User  │ │Product│  │ Order │ │Payment │
│Service│ │Service│  │Service│ │Service │
└───┬───┘ └───┬──┘  └───┬───┘ └───┬────┘
    │         │          │         │
┌───▼───┐ ┌──▼───┐  ┌───▼───┐ ┌───▼────┐
│User DB│ │ProdDB│  │OrderDB│ │Payment │
│       │ │      │  │       │ │  DB    │
└───────┘ └──────┘  └───────┘ └────────┘
```

### Các Services:
1. **User Service**: Quản lý users, authentication
2. **Product Service**: Quản lý products, inventory
3. **Order Service**: Quản lý orders
4. **API Gateway**: Route requests đến các services

### Tech Stack cho Project 1:
- Spring Boot 3.x
- Spring Cloud Gateway
- MySQL/PostgreSQL
- Spring Data JPA
- Maven/Gradle

---

## 📝 Lưu ý học tập

1. **Thực hành từng bước:** Đừng nhảy cóc, hiểu kỹ từng pattern trước khi chuyển sang pattern tiếp theo
2. **Viết test:** Đảm bảo mỗi pattern được test kỹ
3. **Documentation:** Ghi chú lại những gì học được
4. **So sánh:** Hiểu khi nào dùng pattern nào
5. **Thực tế:** Nghĩ về use cases thực tế cho mỗi pattern

---

## 🔗 Resources tham khảo

- [Microservices Patterns - Chris Richardson](https://microservices.io/patterns/)
- [Spring Cloud Documentation](https://spring.io/projects/spring-cloud)
- [Event-Driven Architecture](https://martinfowler.com/articles/201701-event-driven.html)
