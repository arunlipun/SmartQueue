# 🚀 SmartQueue: Production-Grade Microservices Architecture

Welcome to **SmartQueue**, a highly scalable, secure, and resilient Restaurant Order & Kitchen Queue Management system. Built using **Spring Boot (Java 21)** and **Spring Cloud**, this project implements enterprise-level design patterns including Zero-Trust Security, Redis Caching, Rate Limiting, and Asynchronous Background Processing.

---

## 🎯 Why I Built This (Real-World Problem Solved)

In traditional restaurant management systems, handling peak-hour traffic, managing inventory without overbooking, and ensuring seamless kitchen operations are massive challenges. 

**Problems Solved:**
1. **Inventory Mismatch & Overselling:** Implemented a strict `reserve-confirm-release` stock workflow. Inventory is locked the moment an order is placed, preventing double-booking.
2. **Slow API Response Times:** By integrating Redis Caching, API response times were reduced by **99%** (from ~6 seconds to **22 milliseconds**), enabling the system to handle massive concurrent user requests without crashing the database.
3. **Manual Kitchen Workflow:** Built an automatic FIFO (First-In-First-Out) queue with a Spring `@Scheduled` job. It auto-assigns orders to the kitchen based on real-time capacity, eliminating manual intervention.
4. **Security Threats (Brute Force & Data Leaks):** Implemented a centralized API Gateway with JWT Authentication, Role-Based Access Control, and Redis Rate Limiting to secure the system from unauthorized access and DDoS attacks.

---

## 🏗️ System Architecture & Request Flow

The system follows a strictly **Zero Trust Architecture**. Client requests are never sent directly to internal microservices. The **API Gateway** acts as the single entry point for routing, security checks, and rate limiting.

### 📊 End-to-End Architecture Flow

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
