# ITSM Incident Service

Core incident management microservice built with Hexagonal Architecture. Manages the full lifecycle of IT incidents: create, assign, investigate, resolve, close.

## Architecture

```
adapter/in/rest/         → REST controllers (inbound)
adapter/out/persistence/ → JPA + Azure SQL (outbound)
adapter/out/messaging/   → Kafka publisher + Outbox relay
adapter/out/feign/       → Feign clients (SLA, User services)
application/port/        → Inbound + Outbound ports
application/usecase/     → Use case implementations
domain/model/            → Aggregate root, enums, value objects
domain/event/            → Domain events
config/                  → DB, Redis, Kafka, Security, Swagger
```

## Run Locally (Dev Profile — no external deps)

```bash
mvn clean package -DskipTests
java -jar target/incident-service-1.0.0-SNAPSHOT.jar \
  --spring.profiles.active=dev
```

The dev profile uses H2 in-memory DB, simple cache, and requires no Kafka/Redis/Eureka.

## Run with Full Stack

Requires: SQL Server, Redis, Kafka, Eureka

```bash
java -jar target/incident-service-1.0.0-SNAPSHOT.jar \
  --AZURE_SQL_HOST=localhost \
  --AZURE_SQL_PORT=1433 \
  --AZURE_SQL_DB=itsm_incidents \
  --AZURE_SQL_USER=SA \
  --AZURE_SQL_PASSWORD=YourPassword123 \
  --REDIS_HOST=localhost \
  --REDIS_PORT=6379 \
  --REDIS_PASSWORD=your_password \
  --REDIS_SSL=false \
  --KAFKA_BOOTSTRAP_SERVERS=localhost:9092 \
  --EUREKA_URL=http://localhost:8761/eureka/ \
  --JWT_SECRET=your-256-bit-secret-key-at-least-32-characters
```

## API Endpoints

Base: `http://localhost:8081/api/v1/tenants/{tenantId}/incidents`

| Method | Path | Description |
|---|---|---|
| POST | `/` | Create incident |
| GET | `/{id}` | Get by ID |
| GET | `/` | List (paged) |
| GET | `/by-status/{status}` | Filter by status |
| PATCH | `/{id}/assign` | Assign |
| PATCH | `/{id}/start-progress` | Start progress |
| PATCH | `/{id}/resolve` | Resolve |
| PATCH | `/{id}/close` | Close |
| PATCH | `/{id}/reopen` | Reopen |
| DELETE | `/{id}` | Cancel (Admin) |

Swagger UI: `http://localhost:8081/swagger-ui/index.html`

## Docker

```bash
docker build -t itsm-incident-service:latest .
docker run -p 8081:8081 \
  -e SPRING_PROFILES_ACTIVE=dev \
  itsm-incident-service:latest
```
