# ticket-booking-engine

A distributed backend for high-concurrency ticket booking. Built to practice real-world e-commerce architecture

## Architecture
Multi-module Maven project:
- auth-service (Port 8080): User registration, login, JWT generation.
- ticket-service (Port 8082): Manages events, seat availability, reservations.
- payment-service (Port 8083): Listens to Kafka, simulates payment, emits result.
- shared: Shared DTOs and Kafka payloads to prevent schema drift.

## Tech Stack
- Java 25, Spring Boot 4
- PostgreSQL (One DB per service)
- Redis (Cache-aside with TTL), Apache Kafka
- Spring Security, JWT Authentication

## Running locally

### Prerequisites
Java 25 (Temurin), Maven, PostgreSQL, Docker.
### 1. Start Infrastructure (Docker)

#### Start Redis
```
docker run -d -p 6379:6379 --name redis redis
```
#### Start Zookeeper & Kafka (Zookeeper must start first)
```
docker run -d --name zookeeper -p 2181:2181 confluentinc/cp-zookeeper:7.4.0
```
```
docker run -d --name kafka -p 9092:9092 --link zookeeper -e KAFKA_ZOOKEEPER_CONNECT=zookeeper:2181 -e KAFKA_OFFSETS_TOPIC_REPLICATION_FACTOR=1 confluentinc/cp-kafka:7.4.0
```

### 2. Setup Databases
Create PostgreSQL databases: ticket_booking_auth, ticket_booking_ticket
### 3. Environment Variables
Set:
- DB_PASSWORD: your PostgreSQL password
- JWT_SECRET: long random string
### 4. Start Services
Run in order: auth-service, ticket-service, payment-service.

## API Endpoints
Auth Service (8080):
- POST /register
- POST /login
- GET /me (Requires JWT)

Ticket Service (8082):
- GET /events
- GET /events/{id} (Cached in Redis)
- POST /events
- DELETE /events/{id}
- GET /events/pricesum
- POST /events/{id}/reserve
- GET /reservations

## Roadmap

This project is actively being built in public. Current progress toward the final distributed architecture:

- [x] REST APIs & Database integration (PostgreSQL)
- [x] JWT Authentication
- [x] Caching layer (Redis)
- [x] Event-driven messaging (Kafka)
- [ ] API Gateway (Spring Cloud Gateway)
- [ ] Containerization (Docker & Docker Compose)
- [ ] CI/CD Pipeline (GitHub Actions)
- [ ] Monitoring & Metrics (Prometheus & Grafana)
- [ ] Orchestration (Kubernetes / Minikube)