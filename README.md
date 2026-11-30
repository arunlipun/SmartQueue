# 🚀 SmartQueue: Production-Grade Microservices Architecture

Welcome to **SmartQueue**, a highly scalable and secure Restaurant Order & Kitchen Queue Management system built using **Spring Boot (Java 21)**. This project implements Enterprise-level security, caching, and asynchronous processing.

## 🏗️ System Architecture & Flow

The system follows a **Zero Trust Architecture**. All external requests must pass through the **API Gateway**, which handles authentication, rate-limiting, and routing.

```mermaid
sequenceDiagram
    autonumber
    actor User as 👤 User / Admin / Kitchen
    participant GW as 🛡️ API Gateway (8080)
    participant Redis as ⚡ Redis Cache
    participant Auth as 🔐 Auth Service (8084)
    participant Menu as 🍔 Menu Service (8081)
    participant Order as 📦 Order Service (8082)
    participant DB as 🗄️ MySQL Database

    %% Login Flow
    rect rgb(240, 255, 240)
    Note over User, Auth: 1. Authentication (Login)
    User->>GW: POST /auth/login (credentials)
    GW->>Redis: Check Rate Limit (Max 5 req/min)
    alt Limit Exceeded
        Redis-->>GW: 429 Too Many Requests
        GW-->>User: Blocked
    else Limit OK
        GW->>Auth: Forward request
        Auth->>DB: Verify User & Generate JWT
        Auth-->>GW: Return Access & Refresh Token
        GW-->>User: 200 OK (JWT Token)
    end
    end

    %% Menu Flow with Caching
    rect rgb(240, 248, 255)
    Note over User, Menu: 2. Fetching Menu (Caching in Action)
    User->>GW: GET /api/v1/menu/1 (Header: Bearer JWT)
    GW->>GW: Verify JWT Signature & Extract Role
    GW->>Menu: Forward Request (Adds X-Auth-User, X-Auth-Role)
    Menu->>Redis: Check if "menuItem:1" exists
    alt Cache Hit (Data found)
        Redis-->>Menu: Return Cached JSON Data (Time: 22ms)
    else Cache Miss (Not found)
        Menu->>DB: SELECT * FROM menu_items WHERE id=1
        DB-->>Menu: Return Data
        Menu->>Redis: Save to Cache
    end
    Menu-->>GW: 200 OK (JSON)
    GW-->>User: 200 OK
    end

    %% Order Flow with Internal Feign
    rect rgb(255, 250, 240)
    Note over User, Order: 3. Creating an Order (Service-to-Service)
    User->>GW: POST /api/v1/orders (Order Details)
    GW->>Order: Forward Request (with Auth Headers)
    Order->>Menu: [Feign Client] Check Stock & Reserve
    Note right of Menu: Internal call forwards JWT headers
    Menu-->>Order: Stock Reserved
    Order->>DB: Save Order (Status: PENDING)
    Order-->>GW: 201 Created
    GW-->>User: Order Confirmed!
    end

    %% Background Scheduler
    rect rgb(255, 240, 245)
    Note over Order, Menu: 4. Async Kitchen Processing (Every 5s)
    Order->>Menu: [Spring @Scheduled] Auto-assign pending orders
    Note right of Menu: FIFO Queue Logic based on Capacity
    end
