# Fitness Tracker — Spring Boot Microservices

A full-stack fitness tracking application built with a microservices architecture. Users can log workouts and receive AI-generated recommendations powered by Google Gemini. The system uses Keycloak for authentication, Kafka for async messaging between services, and a React frontend.

---

## Architecture Overview

```
fitness-frontend (React + Vite)
        │
        ▼ HTTP (port 8080)
┌──────────────────┐
│   API Gateway    │  ← Keycloak JWT validation, CORS, user auto-sync
└────────┬─────────┘
         │  routes to
  ┌──────┴───────┐
  │              │
  ▼              ▼
User Service   Activity Service ──(Kafka)──► AI Service
(PostgreSQL)   (MongoDB)                     (MongoDB)
         │
         ▼
  Config Server  ◄── all services fetch config
  Eureka Server  ◄── all services register for discovery
```

### Services

| Service | Port | Description |
|---|---|---|
| `eureka` | 8761 | Service registry (Netflix Eureka) |
| `configserver` | 8888 | Centralised config server (Spring Cloud Config, native profile) |
| `gateway` | 8080 | API Gateway — JWT auth, CORS, Keycloak user auto-registration |
| `userservice` | — | User registration & lookup (PostgreSQL + JPA) |
| `activityservice` | — | Log and retrieve fitness activities (MongoDB + Kafka producer) |
| `aiservice` | — | Consumes activity events via Kafka, calls Google Gemini, stores AI recommendations (MongoDB) |
| `fitness-frontend` | 5173 | React 19 SPA with MUI, Redux Toolkit, and OAuth2 PKCE login |

---

## Tech Stack

**Backend**
- Java 21, Spring Boot 4.0.x, Spring Cloud 2025.1.0
- Spring Cloud Gateway (WebFlux), Netflix Eureka, Spring Cloud Config
- Spring Security OAuth2 Resource Server (JWT / Keycloak)
- Spring Data JPA (PostgreSQL), Spring Data MongoDB
- Apache Kafka (activity events → AI recommendations)
- Google Gemini API (AI fitness analysis)
- Lombok, Loki4j (log shipping)

**Frontend**
- React 19, Vite 8, React Router 7
- MUI (Material UI) v7
- Redux Toolkit, Axios
- `react-oauth2-code-pkce` for Keycloak PKCE flow

---

## Prerequisites

- Java 21+
- Maven 3.9+
- Node.js 20+ / npm
- PostgreSQL (for User Service)
- MongoDB (for Activity Service and AI Service)
- Apache Kafka + Zookeeper
- Keycloak instance (realm + client configured)
- Google Gemini API key

---

## Getting Started

### 1. Start infrastructure

Start PostgreSQL, MongoDB, Kafka/Zookeeper, and Keycloak using Docker or your preferred method.

### 2. Start backend services (in order)

```bash
# 1. Eureka (service registry)
cd eureka && ./mvnw spring-boot:run

# 2. Config Server
cd configserver && ./mvnw spring-boot:run

# 3. User Service
cd userservice && ./mvnw spring-boot:run

# 4. Activity Service
cd activityservice && ./mvnw spring-boot:run

# 5. AI Service
cd aiservice && ./mvnw spring-boot:run

# 6. Gateway
cd gateway && ./mvnw spring-boot:run
```

All services except Eureka and Config Server fetch their configuration from the Config Server on startup.

### 3. Start the frontend

```bash
cd fitness-frontend
npm install
npm run dev
```

The app runs at `http://localhost:5173` and proxies API calls through the gateway at `http://localhost:8080`.

---

## Configuration

Each service has an `application.yml` under `src/main/resources`. Key values to set:

**User Service** — PostgreSQL connection URL, username, password.

**Activity Service & AI Service** — MongoDB URI, Kafka broker address, Kafka topic name.

**AI Service** — Gemini API URL and key:
```yaml
gemini:
  api:
    url: https://generativelanguage.googleapis.com/v1beta/models/gemini-pro:generateContent
    key: YOUR_GEMINI_API_KEY
```

**Gateway** — Keycloak issuer URI for JWT validation, User Service URL for auto-sync:
```yaml
spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: http://localhost:9090/realms/YOUR_REALM
```

**Frontend** — Update `src/` Keycloak client config with your realm, client ID, and redirect URIs.

---

## How It Works

1. The user logs in via the React frontend using Keycloak PKCE OAuth2.
2. All API calls are routed through the Gateway with a Bearer JWT.
3. The Gateway's `KeycloakUserSyncFilter` parses the JWT, checks if the user exists in User Service, and auto-registers them on first request — no separate sign-up flow needed.
4. The user logs a fitness activity via the Activity Service. After persisting to MongoDB, the service publishes the activity to a Kafka topic.
5. The AI Service consumes the Kafka event and calls the Google Gemini API with a structured prompt. The resulting recommendation (analysis, improvements, next-workout suggestions, safety tips) is stored in MongoDB and written back to the Activity document.
6. The frontend polls/fetches the activity and displays the AI recommendation alongside the workout data.

---

## Project Structure

```
fitness-microservices/
├── eureka/                 # Eureka Server
├── configserver/           # Spring Cloud Config Server
├── userservice/            # User management (PostgreSQL)
├── activityservice/        # Activity tracking (MongoDB + Kafka)
├── aiservice/              # AI recommendations (MongoDB + Kafka + Gemini)
├── gateway/                # API Gateway + Security
└── fitness-frontend/       # React SPA
```

---

## Contributing

Pull requests are welcome. For significant changes please open an issue first to discuss what you'd like to change.

---

## License

[MIT](LICENSE)
