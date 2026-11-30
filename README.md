# 🚀 SmartQueue: Production-Grade Microservices Architecture

Welcome to **SmartQueue**, a highly scalable, secure, and resilient Restaurant Order & Kitchen Queue Management system. Built with **Spring Boot (Java 21)** and **Spring Cloud**, this project implements Enterprise-level design patterns including API Gateway routing, Zero-Trust Security, Redis Caching, and Asynchronous Background Processing.

---

## 🏗️ System Architecture & Request Flow

The system strictly follows a **Microservices Architecture** with a centralized **API Gateway** acting as the single entry point. All external traffic is authenticated and rate-limited before reaching the internal services.

```mermaid
sequenceDiagram
    autonumber
    actor Client as 👤 User / Admin / Kitchen
    participant GW as 🛡️ API Gateway (8080)
    participant Redis as ⚡ Redis (Cache & Rate Limit)
    participant Auth as 🔐 Auth Service (8084)
    participant Menu as 🍔 Menu Service (8081)
    participant Order as 📦 Order Service (8082)
    participant DB as 🗄️ MySQL Database

    %% 1. Login and Rate Limiting
    rect rgb(240, 248, 255)
    Note over Client, Auth: 1. Authentication & Rate Limiting
    Client->>GW: POST /auth/login
    GW->>Redis: Check IP Rate Limit (Max 5 req/min)
    alt Limit Exceeded
        Redis-->>GW: Limit Reached
        GW-->>Client: 429 Too Many Requests
    else Limit OK
        GW->>Auth: Forward credentials
        Auth->>DB: Verify User & Generate JWT
        Auth-->>GW: Return JWT Token
        GW-->>Client: 200 OK (Token Received)
    end
    end

    %% 2. Menu Fetching with Caching
    rect rgb(240, 255, 240)
    Note over Client, Menu: 2. High-Performance Caching (Read Flow)
    Client->>GW: GET /api/v1/menu/1 (Bearer Token)
    GW->>GW: Verify JWT & Add Headers (X-Auth-User, X-Auth-Role)
    GW->>Menu: Forward Request
    Menu->>Redis: Check Cache for "menuItem:1"
    alt Cache Hit (Fast: 22ms)
        Redis-->>Menu: Return JSON Data
    else Cache Miss (Slow: DB Query)
        Menu->>DB: SELECT * FROM menu_items
        DB-->>Menu: Return Data
        Menu->>Redis: Save to Cache (@Cacheable)
    end
    Menu-->>GW: 200 OK (JSON)
    GW-->>Client: 200 OK
    end

    %% 3. Order Creation & Internal Feign Call
    rect rgb(255, 250, 240)
    Note over Client, Order: 3. Internal Service Communication (Zero Trust)
    Client->>GW: POST /api/v1/orders (Create Order)
    GW->>Order: Forward Request
    Order->>Menu: [Feign Client] Check & Reserve Stock
    Note right of Order: Feign Interceptor forwards JWT Headers
    Menu-->>Order: Stock Reserved
    Order->>DB: Save Order (Status: PENDING)
    Order-->>GW: 201 Created
    GW-->>Client: Order Confirmed
    end

    %% 4. Background Scheduling
    rect rgb(255, 240, 245)
    Note over Order, Menu: 4. Async Kitchen Processing (Every 5s)
    Order->>Menu: [Spring @Scheduled] Auto-assign Pending Orders
    Note right of Order: FIFO Queue Logic based on dynamic Kitchen Capacity
    end