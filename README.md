# 🚀 SmartQueue: Production-Grade Microservices Architecture

Welcome to **SmartQueue**, a highly scalable, secure, and resilient Restaurant Order & Kitchen Queue Management system. Built using **Spring Boot (Java 21)** and **Spring Cloud**, this project implements enterprise-level design patterns including Zero-Trust Security, Redis Caching, and Asynchronous Background Processing.

---

## 🏗️ System Architecture & Flow

The system strictly follows a **Microservices Architecture**. All external traffic from the client (User, Admin, Kitchen) must pass through the **API Gateway**, which acts as a single entry point for authentication, rate-limiting, and routing.

### 📊 Architecture Diagram
```text
                                +-----------------------------+
                                |   👤 Client (Postman/App)   |
                                +--------------+--------------+
                                               |
                                               | 1. Sends Request (JWT Token)
                                               v
                                +-----------------------------+
                                | 🛡️ API Gateway (Port 8080)  |
                                |-----------------------------|
                                | - JWT Verification          |
                                | - Rate Limiting (Redis)     |
                                | - Routing (Eureka)          |
                                +--------------+--------------+
                                               |
                 +-----------------------------+-----------------------------+
                 |                             |                             |
                 | 2. /auth/**                 | 3. /api/v1/menu/**          | 4. /api/v1/orders/**
                 v                             v                             v
      +-------------------+         +-------------------+         +-------------------+
      | 🔐 Auth Service   |         | 🍔 Menu Service   |         | 📦 Order Service  |
      |    (Port 8084)    |         |    (Port 8081)    |         |    (Port 8082)    |
      +---------+---------+         +---------+---------+         +---------+---------+
                |                             |                             |
                |                             | 5. Internal Feign Call      |
                |                             |<----------------------------+
                |                             |    (Check & Reserve Stock)  |
                |                             |                             |
                | 6. Cache Check              | 7. DB Query (If Cache Miss) | 8. DB Query
                v                             v                             v
      +-------------------+         +-------------------+         +-------------------+
      |   🗄️ MySQL DB     |         |   ⚡ Redis Cache  |         |   🗄️ MySQL DB     |
      +-------------------+         +-------------------+         +-------------------+





🔄 Step-by-Step Request Flow
1. Authentication & Rate Limiting

User sends login credentials to the API Gateway.

Gateway checks Redis for the user's IP rate limit (Max 5 req/min). If exceeded, returns 429 Too Many Requests.

If limit is okay, Gateway routes to Auth Service, which verifies the user in MySQL and returns a JWT Token.

2. Fetching Menu (Caching in Action)

User requests a menu item via Gateway.

Gateway verifies the JWT and forwards the request with user headers (X-Auth-User, X-Auth-Role).

Menu Service checks Redis Cache first.

If found (Cache Hit), returns data instantly (22ms).

If not found (Cache Miss), queries MySQL, saves to Redis, and then returns.

3. Creating an Order (Service-to-Service)

User places an order via Gateway -> Order Service.

Order Service uses Feign Client to internally call Menu Service to reserve stock.

The Feign Interceptor ensures the user's JWT headers are securely forwarded.

Order is saved in the database with PENDING status.

4. Asynchronous Kitchen Processing

A Spring @Scheduled background job runs every 5 seconds.

It fetches pending orders from the FIFO queue and auto-assigns them to the kitchen based on dynamic capacity limits.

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
git clone https://github.com/arunlipun/SmartQueue.git
cd SmartQueue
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

Aap isko copy-paste kar lein. Ye aapke project ka sabse best documentation banega jisme Architecture, Features, aur Tech Stack—sab kuch ek hi jagah par milega.
