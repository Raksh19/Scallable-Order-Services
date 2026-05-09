# order-service

Independent Spring Boot microservice repository for ecommerce order placement.

## Responsibilities
- Accept order creation requests
- Fetch product details from `catalog-service`
- Reduce catalog inventory after successful validation
- Persist order headers and line items
- Expose order query endpoints

## Tech stack
- Java 21
- Spring Boot 3.4.5
- Spring Web, Spring Data JPA, Validation, Actuator
- `RestClient` for synchronous service-to-service communication
- PostgreSQL for Docker/Kubernetes
- H2 for tests and quick local startup
- Gradle Wrapper with Kotlin DSL (`build.gradle.kts`)

## Main endpoints
- `POST /api/v1/orders`
- `GET /api/v1/orders`
- `GET /api/v1/orders/{id}`
- `GET /actuator/health`

## Local run
Start `catalog-service` first, then run:
```bash
export JAVA_HOME=$(/usr/libexec/java_home -v 21)
export CATALOG_SERVICE_BASE_URL=http://localhost:8081
./gradlew bootRun
```

## Docker-only run
```bash
docker compose up --build
```

## Database initialization
- PostgreSQL bootstrap SQL lives in `db/init/01-schema.sql`
- Docker Compose mounts that file into `/docker-entrypoint-initdb.d`
- The service then starts with `SPRING_JPA_HIBERNATE_DDL_AUTO=validate` so the entity mappings must match the SQL schema exactly
- When running this repository alone in Docker, `catalog-service` should already be available on the host at `http://localhost:8081`

## Git note
This folder is intentionally standalone so it can be pushed as its own Git repository for the assignment requirement.

