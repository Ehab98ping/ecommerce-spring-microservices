<div align="center">

# 🛒 E-Commerce Microservices

**A Spring Boot reference architecture for synchronous REST + asynchronous event-driven microservices**

[![Java](https://img.shields.io/badge/Java-26-orange?logo=openjdk&logoColor=white)](#)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.1.0-brightgreen?logo=springboot&logoColor=white)](#)
[![Virtual Threads](https://img.shields.io/badge/Concurrency-Virtual%20Threads-blueviolet)](#)
[![Resilience4j](https://img.shields.io/badge/Resilience-Circuit%20Breaker%20%7C%20Bulkhead-red)](#)
[![Spring Cloud](https://img.shields.io/badge/Spring%20Cloud-Gateway%20%7C%20Eureka-6DB33F?logo=spring)](#)
[![Kafka](https://img.shields.io/badge/Apache%20Kafka-KRaft-231F20?logo=apachekafka&logoColor=white)](#)
[![PostgreSQL](https://img.shields.io/badge/PostgreSQL-DB--per--service-4169E1?logo=postgresql&logoColor=white)](#)
[![Docker](https://img.shields.io/badge/Docker-Compose-2496ED?logo=docker&logoColor=white)](#)
[![Kubernetes](https://img.shields.io/badge/Kubernetes-Local-326CE5?logo=kubernetes&logoColor=white)](#)

</div>

---

## 📖 Overview

This project is a hands-on reference implementation of a **microservices e-commerce backend**, built with **Spring Boot 4.1.0** on **Java 26**. It demonstrates two complementary communication styles side by side:

- **Synchronous REST** (via OpenFeign) for request/response flows that need an immediate answer
- **Asynchronous events** (via Apache Kafka) for decoupled, non-blocking business workflows

It also showcases production-adjacent patterns: service discovery, an API gateway, database-per-service isolation, the transactional outbox pattern for reliable event publishing, distributed tracing, **virtual threads** for lightweight concurrency, and **JDBC lazy initialization** for faster service startup.

## 📑 Table of Contents

- [Features](#-features)
- [Architecture](#-architecture)
- [Services](#-services)
- [Communication Patterns](#-communication-patterns)
- [API Gateway Routes](#-api-gateway-routes)
- [Getting Started](#-getting-started)
- [Accessing the Application](#-accessing-the-application)
- [Infrastructure](#-infrastructure)
- [Project Structure](#-project-structure)
- [Design Notes](#-design-notes)

## ✨ Features

| | |
|---|---|
| 🧭 | Service discovery with **Eureka** |
| 🚪 | API Gateway using **Spring Cloud Gateway** |
| 🔗 | Synchronous service-to-service calls via **OpenFeign** |
| ⚡ | Asynchronous, event-driven communication with **Apache Kafka** |
| 📦 | **Transactional Outbox Pattern** for reliable event publishing |
| 🔍 | Distributed tracing with **Zipkin** |
| 🗄️ | **Database-per-service** architecture |
| 🧵 | **Virtual threads** for lightweight, high-throughput concurrency |
| ⏱️ | **JDBC lazy initialization** for faster service startup |
| 🛡️ | **Circuit breakers & bulkheads** (Resilience4j) at the API Gateway |
| 🚀 | Independently deployable microservices |

## 🏗️ Architecture

```mermaid
flowchart TD
    Client([Client])
    Gateway[API Gateway :8765]
    Product[Product Service :8100]
    Order[Order Service :8200]
    Inventory[Inventory Service :8300]
    Notification[Notification Service :8400]
    Kafka[(Apache Kafka)]

    Client --> Gateway
    Gateway --> Product
    Gateway --> Order
    Gateway --> Inventory
    Gateway --> Notification

    Order -- "REST (stock reservation)" --> Inventory

    Product -. "PRODUCT_CREATED" .-> Kafka
    Order -. "ORDER_CANCELLED / ORDER_DELIVERED" .-> Kafka
    Kafka -. events .-> Inventory
    Kafka -. events .-> Notification
```

**Legend:** solid arrows = synchronous REST · dotted arrows = asynchronous Kafka events

## 🧩 Services

| Service | Port | Purpose |
|---|---:|---|
| `naming-server` | 8761 | Eureka service registry |
| `api-gateway` | 8765 | Single entry point / routing |
| `product-service` | 8100 | Product & category management |
| `order-service` | 8200 | Order management |
| `inventory-service` | 8300 | Inventory & stock management |
| `notification-service` | 8400 | Notification consumer |
| `zipkin-server` | 9411 | Distributed tracing UI |

## 🔄 Communication Patterns

### Synchronous (REST)
Used whenever an immediate response is required:
- Client → API Gateway → Product Service
- Client → API Gateway → Order Service
- Order Service → Inventory Service (stock reservation)

### Asynchronous (Kafka events)
Used for non-blocking business workflows.

**Published events**

| Event | Producer |
|---|---|
| `PRODUCT_CREATED` | Product Service |
| `ORDER_CANCELLED` | Order Service |
| `ORDER_DELIVERED` | Order Service |

**Consumers**

- **Inventory Service** — updates stock on `PRODUCT_CREATED`, restores stock on `ORDER_CANCELLED`
- **Notification Service** — sends notifications on `ORDER_DELIVERED`

## ⚙️ Runtime & Performance

- **Virtual threads** (`spring.threads.virtual.enabled=true`) are enabled across services, letting each request run on a lightweight platform thread without pinning an OS thread for the duration of blocking I/O calls (REST, JDBC, Kafka).
- **JDBC lazy initialization** defers datasource/connection-pool setup until the first actual database access, trimming service startup time — especially useful when services spin up independently or scale out frequently.

## 🌐 API Gateway Routes

| Route | Destination |
|---|---|
| `/product/api/v1/**` | Product Service |
| `/orders/api/v1/**` | Order Service |
| `/inventory/api/v1/**` | Inventory Service |
| `/notifications/api/v1/**` | Notification Service |

**Example requests**

```http
GET  http://localhost:8765/product/api/v1/products
POST http://localhost:8765/orders/api/v1/orders
GET  http://localhost:8765/inventory/api/v1/stocks/product/PRODUCT-001
```

## 🚀 Getting Started

### Prerequisites
- Java 26
- Docker & Docker Compose (or a local Kubernetes cluster)
- Gradle

### Option 1 — Docker Compose

```bash
git checkout development
docker compose up --build
```

### Option 2 — Local Kubernetes

```bash
git checkout development
```

Deploy using the manifests provided in kubernetes directory.

> 💡 Intended for local clusters such as Docker Desktop Kubernetes, Minikube, or Kind.

## 🔗 Accessing the Application

| Service | URL |
|---|---|
| Eureka | http://localhost:8761 |
| API Gateway | http://localhost:8765 |
| Zipkin | http://localhost:9411 |
| Kafka | http://localhost:29092 |

## 🏛️ Infrastructure

Provisioned via Docker Compose or Kubernetes, depending on the branch:

- PostgreSQL database per microservice
- Apache Kafka (KRaft mode)
- Eureka service registry
- Spring Cloud Gateway
- Zipkin
- Shared network between services

## 📂 Project Structure

```text
spring-microservice/
├── api-gateway/
├── inventory-service/
├── naming-server/
├── notification-service/
├── order-service/
├── product-service/
├── docker-compose/        # docker-compose branch
├── kubernetes/             # kubernetes-local branch
└── README.md
```

## 📝 Design Notes

- Each microservice owns its own database — no shared schemas.
- Synchronous REST is used only where an immediate response is required.
- Business events propagate asynchronously via Kafka.
- The transactional outbox pattern guarantees reliable event publishing even under partial failures.
- Distributed tracing is enabled across all services via Zipkin.
- The project is designed to deploy identically via Docker Compose or a local Kubernetes cluster.
- Virtual threads handle blocking I/O efficiently without the overhead of large OS-thread pools, well suited to the request/response and REST-to-REST calls in this project.
- JDBC lazy initialization keeps each service's startup lean, which matters more here than in a monolith since every service pays its own startup cost independently.
- The API Gateway applies **circuit breakers and bulkheads (Resilience4j)** to protect downstream services from cascading failures and resource exhaustion under load.