# 🚀 SmartQueue: Production-Grade Microservices Architecture

<<<<<<< HEAD
Welcome to **SmartQueue**, a highly scalable, secure, and resilient Restaurant Order & Kitchen Queue Management system. Built with **Spring Boot (Java 21)** and **Spring Cloud**, this project implements Enterprise-level design patterns including API Gateway routing, Zero-Trust Security, Redis Caching, and Asynchronous Background Processing.

---

## 🏗️ System Architecture & Request Flow

The system strictly follows a **Microservices Architecture** with a centralized **API Gateway** acting as the single entry point. All external traffic is authenticated and rate-limited before reaching the internal services.
=======
Welcome to **SmartQueue**, a highly scalable and secure Restaurant Order & Kitchen Queue Management system built using **Spring Boot (Java 21)**. This project implements Enterprise-level security, caching, and asynchronous processing.

## 🏗️ System Architecture & Flow

The system follows a **Zero Trust Architecture**. All external requests must pass through the **API Gateway**, which handles authentication, rate-limiting, and routing.
>>>>>>> 5edc252ee580ba6e090275a829481ceff6711b53

```mermaid
sequenceDiagram
    autonumber
<<<<<<< HEAD
    actor Client as 👤 User / Admin / Kitchen
    participant GW as 🛡️ API Gateway (8080)
    participant Redis as ⚡ Redis (Cache & Rate Limit)
=======
    actor User as 👤 User / Admin / Kitchen
    participant GW as 🛡️ API Gateway (8080)
    participant Redis as ⚡ Redis Cache
>>>>>>> 5edc252ee580ba6e090275a829481ceff6711b53
    participant Auth as 🔐 Auth Service (8084)
    participant Menu as 🍔 Menu Service (8081)
    participant Order as 📦 Order Service (8082)
    participant DB as 🗄️ MySQL Database

<<<<<<< HEAD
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
=======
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





🌟 Key Technical Implementations
1. 🔐 Enterprise Security (Zero Trust)
JWT Authentication: Stateless token-based authentication using jjwt. Tokens contain username, role, and userId.

API Gateway Security: The Gateway acts as a Global Filter. It intercepts all requests, verifies JWT signatures, and routes traffic.

Role-Based Access Control (RBAC): @PreAuthorize implemented across controllers (e.g., Only ROLE_ADMIN can modify the menu).

Data-Level Ownership: Users can only view or cancel their own orders. Custom @PreAuthorize logic validates the userId against the database record.

Internal Security: Direct service access is prevented. The Gateway forwards user context via X-Auth-User and X-Auth-Role headers. A custom GatewayHeaderAuthFilter validates these headers in downstream services.

2. ⚡ Performance Optimization & Caching
Redis Caching: Implemented @Cacheable on read-heavy endpoints (Menu Service). Reduced API response time by 99% (from ~6 seconds to 22 milliseconds).

Cache Eviction Strategy: Used @CacheEvict on write operations to ensure users never see stale data when inventory or menu updates occur.

Custom Serializers: Configured GenericJacksonJsonRedisSerializer with type info to prevent ClassCastException (LinkedHashMap) during deserialization in Spring Boot 4.

3. 🚦 API Gateway & Resilience
Rate Limiting: Implemented Redis Token Bucket algorithm at the Gateway to prevent Brute-Force login attacks (429 Too Many Requests).

Service Discovery: Eureka Server integration for dynamic load balancing using lb:// URIs.

Feign Interceptor: Ensures secure service-to-service communication by propagating the user's Authorization headers in internal calls.

4. ⏱️ Asynchronous Processing
Spring @Scheduled: A background job runs every 5 seconds in the Kitchen Service to check pending orders.

Auto-Allocation: Automatically assigns orders from the FIFO queue to the kitchen based on dynamic capacity limits (configurable via CommandLineRunner).

🛠️ Technology Stack
Category	Technologies
Backend Core	Java 21, Spring Boot 4.x, Spring Data JPA, Hibernate
Microservices	Spring Cloud (Eureka, API Gateway, OpenFeign, LoadBalancer)
Security	Spring Security 7, JWT (JJWT), BCrypt Password Encoder
Database & Cache	MySQL 8, Redis (Caching & Rate Limiting)
DevOps & Tools	Docker, Postman, Maven, Git, GitHub
⚙️ How to Setup and Run Locally
1. Prerequisites:

Java 21 installed

MySQL running on port 3306

Docker (for Redis)

2. Clone the Repository:

bash
git clone https://github.com/your-username/smartqueue.git
cd smartqueue
3. Start Redis (via Docker):

bash
docker run -d --name redis-cache -p 6379:6379 redis
4. Configure Properties:

Navigate to each service (auth, menu, order, kitchen, gateway).

Rename application.properties.example to application.properties.

Add your local MySQL database credentials and JWT secret key.

5. Run the Services (in order):

discovery-server (Eureka)

api-gateway

auth-service, menu-service, order-service, kitchen-service

6. Testing:

Import the provided SmartQueue.postman_collection.json into Postman.

Test the /auth/login endpoint to generate a JWT.

Use the token to access protected endpoints via the Gateway (localhost:8080).

Documentation maintained by [Arun Mohapatra]

text

---

### 🎯 Ye Document Kyun Best Hai?
1.  **Visual Diagram:** `mermaid` code GitHub par ek sequence diagram banata hai, jise dekh kar hi recruiter samajh jayega ki aapne actual production-level flow banaya hai.
2.  **Buzzwords (Sahi Jagah):** Zero Trust, Cache Eviction, Token Bucket, RBAC, FIFO. Ye words dikhate hain ki aapne architecture ko deeply samjha hai.
3.  **Instant Run:** Recruiter ko run karne ka tarika bhi mil jayega (without revealing your actual passwords).

Bas is text ko copy karke apni `README.md` file mein paste karein aur `git push` kar dein. Aapka GitHub profile ekdum professional lagega!
>>>>>>> 5edc252ee580ba6e090275a829481ceff6711b53
