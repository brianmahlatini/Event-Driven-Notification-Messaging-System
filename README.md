# Event-Driven Notification & Messaging System

Event-Driven Notification & Messaging System is a full-stack notification platform with separate admin and user experiences. It uses a React + TypeScript frontend, Spring Boot backend, PostgreSQL, Kafka, Redis, Spring Security, JWT authentication, and Docker Compose.

The goal of this project is to demonstrate senior backend engineering fundamentals for messaging systems: asynchronous queue-based processing, event-driven architecture, retry handling, scheduled notifications, idempotent delivery guards, role-based access control, relational persistence, cache-backed worker coordination, and a frontend that separates pages, layout, route guards, API helpers, shared models, and feature modules.

## Features

- Register/login flow with role selection during registration for `ADMIN` and `USER`.
- Login accepts only email and password; the backend determines access from the stored role.
- First registered account can become the system administrator.
- Public admin registration is blocked after an admin account already exists.
- JWT-based authentication with Spring Security.
- Admin dashboard route for global notification monitoring.
- User dashboard route for composing and tracking personal notifications.
- Email, SMS, and push notification channels.
- Immediate notification dispatch through Kafka.
- Scheduled notifications that are queued when due.
- Failed notifications move into retry state with exponential backoff.
- Retry budget is stored with each notification.
- Redis idempotency guard prevents duplicate worker processing.
- PostgreSQL stores users, roles, notification payloads, delivery status, retry counts, and scheduling metadata.
- Kafka publishing decouples API requests from worker delivery.
- Dockerized backend, frontend, database, broker, and cache.
- React frontend with protected routes, role-aware navigation, typed API helpers, and reusable layout.

## Screenshots

### Admin Registration

First-time access can register the initial administrator using the requested role dropdown.

![Registration page with admin role dropdown](docs/images/register-admin.png)

### User Registration

Normal users register with the same form and choose `USER` access.

![Registration page with user role dropdown](docs/images/register-user.png)

### Admin Compose Dashboard

Admins can compose email, SMS, and push notifications while retaining access to admin monitoring.

![Admin compose dashboard](docs/images/admin-compose.png)

### Admin Monitor

Admins can inspect global notification traffic from the admin monitor route.

![Admin monitor table](docs/images/admin-monitor.png)

### User Compose Dashboard

Users have a focused notification workspace without admin-only navigation.

![User compose dashboard](docs/images/user-compose.png)

### User History

Users can review their own notification history and delivery state.

![User notification history](docs/images/user-history.png)

## User Roles

### Admin

- Admins can access the admin monitor.
- Admins can view global notification records.
- Admins can create email, SMS, and push notifications.
- Admins can schedule notifications.
- Admins can inspect delivery status, retry count, and failure reason.
- Admins can access all user-level notification features.

### User

- Users can access the user dashboard.
- Users can create email, SMS, and push notifications.
- Users can schedule notifications.
- Users can view their own notification history.
- Users cannot access admin routes or admin APIs.

## Authentication Flow

Registration accepts full name, email, password, and requested role.

The backend intentionally controls final role assignment:

- If no admin exists, registration can create the first `ADMIN`.
- If an admin already exists, new public `ADMIN` registrations are rejected.
- Normal registrations are created as `USER`.

Login accepts email and password only. There is no login role dropdown. The stored database role controls the frontend route access and backend authorization.

Security flow:

```text
React Login/Register
        |
        v
Spring Boot Auth API
        |
        +--> BCrypt password verification
        +--> JWT issued with user role claims
        |
        v
React stores token in localStorage
        |
        v
API helper sends Authorization: Bearer <token>
        |
        v
JWT filter validates token signature
        |
        v
Role-based controller access
```

Public routes:

```text
POST /api/auth/register
POST /api/auth/login
GET  /actuator/health
```

Protected user routes:

```text
GET  /api/auth/me
POST /api/notifications
GET  /api/notifications
GET  /api/notifications/{id}
```

Protected admin routes:

```text
GET  /api/notifications/admin
```

## Tech Stack

### Frontend

- React 18
- TypeScript
- Vite
- React Router
- Browser localStorage session persistence
- Typed API helper
- Protected route component
- Role-aware sidebar navigation
- CSS
- Nginx container for serving the built frontend

### Backend

- Java 17
- Spring Boot 3.3
- Spring Web
- Spring Security
- Spring Data JPA
- Spring Data Redis
- Spring Kafka
- PostgreSQL JDBC
- JWT with jjwt
- BCrypt password hashing
- Maven container build

### Infrastructure

- PostgreSQL 16
- Redis 7
- Kafka in KRaft mode
- Docker
- Docker Compose

## Architecture

```text
React + TypeScript Frontend
        |
        |  HTTP API calls with JWT
        v
Spring Boot Notification API
        |
        +-------------------------+-------------------------+
        |                         |                         |
        v                         v                         v
PostgreSQL                  Redis                     Kafka
Users                       Idempotency keys          notifications.requested
Notifications               Worker processing locks
Delivery state
Retry metadata
Schedules
        |
        v
Notification Workers
Email / SMS / Push adapters
```

## Event-Driven Notification Flow

Notifications are intentionally processed asynchronously.

Flow:

```text
User submits notification
        |
        v
JWT filter authenticates request
        |
        v
NotificationService stores durable request in PostgreSQL
        |
        +--> scheduledAt is future: status SCHEDULED
        |
        +--> immediate: publish NotificationEvent to Kafka
        |
        v
Kafka topic notifications.requested
        |
        v
NotificationDispatcher consumes event
        |
        v
Redis idempotency key guards duplicate processing
        |
        v
Channel adapter sends EMAIL, SMS, or PUSH
        |
        +--> success: status SENT
        |
        +--> failure with retries left: RETRY_PENDING + nextAttemptAt
        |
        +--> failure without retries left: FAILED
```

## Retry And Scheduling

The retry model is stored in PostgreSQL so worker restarts do not lose state.

Retry safety rules:

- Each notification has `retryCount`.
- Each notification has `maxRetries`.
- Failed delivery increments `retryCount`.
- Retry delay uses exponential backoff.
- Retryable records move to `RETRY_PENDING`.
- Exhausted records move to `FAILED`.
- The scheduler polls due `SCHEDULED` and `RETRY_PENDING` notifications.
- Due records are republished to Kafka.

Scheduler flow:

```text
Scheduled task wakes up
        |
        v
Find SCHEDULED notifications with scheduledAt <= now
        |
        v
Find RETRY_PENDING notifications with nextAttemptAt <= now
        |
        v
Publish each due notification to Kafka
        |
        v
Worker attempts delivery
```

## Delivery Channels

The backend has a shared `NotificationSender` interface.

Current local adapters:

- `EmailNotificationSender`
- `SmsNotificationSender`
- `PushNotificationSender`

The local adapters log successful delivery so the full event flow can run without external provider credentials. Production adapters can be added behind the same interface for providers such as SMTP, SendGrid, Twilio, WhatsApp Business API, Firebase Cloud Messaging, or other messaging gateways.

## Kafka Events

The backend publishes notification request events to Kafka after durable persistence.

Topic:

```text
notifications.requested
```

Example event shape:

```json
{
  "notificationId": "uuid",
  "requestedAt": "2026-05-23T09:30:00Z"
}
```

## Project Structure

```text
EVENT-DRIVEN NOTIFICATION & MESSAGING SYSTEM/
  backend/
    Dockerfile                                      Container build for Spring Boot API
    pom.xml                                         Maven dependencies
    src/main/java/com/example/notification/
      NotificationPlatformApplication.java          Spring Boot entry point

      auth/
        AuthController.java                         Register, login, and current-user APIs
        AuthDtos.java                               Login, register, auth response records
        AuthService.java                            Registration, login, role assignment, JWT issuing

      common/
        ApiError.java                               Consistent API error response shape
        GlobalExceptionHandler.java                 JSON exception handling

      config/
        KafkaConfig.java                            Kafka topic, producer, consumer, listener config

      notification/
        Channel.java                                EMAIL, SMS, PUSH
        KafkaNotificationPublisher.java             Kafka event publisher
        NotificationController.java                 User/admin notification APIs
        NotificationDtos.java                       Request and response records
        NotificationEntity.java                     Notification persistence entity
        NotificationEvent.java                      Kafka event payload
        NotificationMapper.java                     Entity-to-response mapping
        NotificationPriority.java                   LOW, NORMAL, HIGH
        NotificationPublisher.java                  Publisher abstraction
        NotificationRepository.java                 Notification queries
        NotificationService.java                    Notification creation and visibility rules
        NotificationStatus.java                     SCHEDULED, QUEUED, PROCESSING, SENT, RETRY_PENDING, FAILED

      security/
        DatabaseUserDetailsService.java             Spring Security user lookup
        JwtAuthenticationFilter.java                Bearer token validation
        JwtService.java                             Token creation and parsing
        Role.java                                   ADMIN, USER
        SecurityConfig.java                         CORS, stateless security, role rules, password encoder
        UserEntity.java                             User entity with BCrypt password hash and role
        UserPrincipal.java                          Authenticated user principal
        UserRepository.java                         User lookup and role existence queries

      worker/
        EmailNotificationSender.java                Local email sender adapter
        NotificationDispatcher.java                 Kafka consumer and delivery coordinator
        NotificationScheduler.java                  Scheduled and retry publisher
        NotificationSender.java                     Channel sender interface
        PushNotificationSender.java                 Local push sender adapter
        SmsNotificationSender.java                  Local SMS sender adapter

    src/main/resources/
      application.yml                               Datasource, Redis, Kafka, JWT, CORS config

    src/test/
      java/com/example/notification/auth/
        AuthServiceTest.java                        Registration role behavior test
      resources/
        application-test.yml                        H2 test profile

  frontend/
    Dockerfile                                      Builds React app and serves with Nginx
    index.html                                      HTML entry
    nginx.conf                                      Nginx SPA fallback and API proxy
    package.json                                    React dependencies and scripts
    tsconfig.json                                   Strict TypeScript configuration
    vite.config.ts                                  Vite dev server and proxy config
    src/
      main.tsx                                      React bootstrap
      App.tsx                                       Route definitions
      styles.css                                    Global app styling
      types.ts                                      Shared frontend domain models

      components/
        ProtectedRoute.tsx                          Auth and role guard route wrapper

      lib/
        api.ts                                      Typed HTTP helper and token store

      modules/
        auth/
          AuthPage.tsx                              Login/register page with register role dropdown
          AuthProvider.tsx                          Session state, login, register, logout

        dashboard/
          AppLayout.tsx                             Sidebar, topbar, nested route outlet
          ComposerPage.tsx                          Notification compose form
          HistoryPage.tsx                           User history and admin monitor page
          NotificationTable.tsx                     Delivery records table

  docs/
    architecture.md                                 Architecture notes
    images/
      register-admin.png                            README screenshot: admin registration
      register-user.png                             README screenshot: user registration
      admin-compose.png                             README screenshot: admin compose dashboard
      admin-monitor.png                             README screenshot: admin monitor
      user-compose.png                              README screenshot: user compose dashboard
      user-history.png                              README screenshot: user history

  infra/
    docker-compose.yml                              Full local stack orchestration

  README.md                                         Project documentation
```

## Data Storage

### PostgreSQL

PostgreSQL stores durable notification system data:

```text
app_users
  id
  full_name
  email
  password_hash
  role
  enabled
  created_at

notifications
  id
  channel
  priority
  status
  recipient
  subject
  body
  scheduled_at
  next_attempt_at
  sent_at
  retry_count
  max_retries
  last_error
  created_by_id
  created_at
  updated_at
```

### Redis

Redis stores short-lived worker idempotency markers:

```text
notification:processing:{notificationId} -> 1
```

The dispatcher sets this key before processing a Kafka event. If another worker sees the same key, it skips duplicate processing.

### Kafka

Kafka receives notification request events:

```text
notifications.requested
```

This keeps the project ready for downstream consumers such as analytics, audit pipelines, provider-specific delivery workers, reporting, or webhook integrations.

## Environment Configuration

Docker Compose provides defaults for local development:

```text
PostgreSQL: postgres:5432
Redis:      redis:6379
Kafka:      kafka:29092
Backend:    backend:8080
Frontend:   frontend:80
```

Important environment variables:

```text
SPRING_DATASOURCE_URL
SPRING_DATASOURCE_USERNAME
SPRING_DATASOURCE_PASSWORD
SPRING_DATA_REDIS_HOST
SPRING_KAFKA_BOOTSTRAP_SERVERS
APP_JWT_SECRET
APP_CORS_ALLOWED_ORIGINS
```

Use a strong rotated `APP_JWT_SECRET` outside local development.

## Run With Docker

Start the full stack:

```powershell
docker compose -f infra/docker-compose.yml up --build
```

Run in the background:

```powershell
docker compose -f infra/docker-compose.yml up --build -d
```

Open:

```text
Frontend: http://localhost:3000
Backend:  http://localhost:8080
Health:   http://localhost:8080/actuator/health
```

Check containers:

```powershell
docker compose -f infra/docker-compose.yml ps
```

View logs:

```powershell
docker compose -f infra/docker-compose.yml logs --tail=100 backend
docker compose -f infra/docker-compose.yml logs --tail=100 frontend
docker compose -f infra/docker-compose.yml logs --tail=100 kafka
```

Stop containers:

```powershell
docker compose -f infra/docker-compose.yml down
```

Fresh start with clean volumes:

```powershell
docker compose -f infra/docker-compose.yml down -v
docker compose -f infra/docker-compose.yml up --build
```

This deletes local PostgreSQL and Redis data.

## Local Frontend Commands

If you want to work on the React app outside Docker:

```powershell
cd frontend
npm.cmd install
npm.cmd run build
npm.cmd run dev
```

PowerShell may block `npm.ps1` depending on your execution policy, so `npm.cmd ...` is the safer Windows command form.

## Local Backend Commands

If infrastructure is already running through Docker:

```powershell
cd backend
mvn spring-boot:run
```

Required local services:

```text
PostgreSQL on localhost:5432
Redis on localhost:6379
Kafka on localhost:9092
```

## Main Pages

```text
/auth          Login and registration page
/app/new       Notification compose page
/app/history   User notification history
/app/admin     Admin monitor
```

## API Routes

### Auth

```text
POST /api/auth/register
POST /api/auth/login
GET  /api/auth/me
```

### Notifications

```text
POST /api/notifications
GET  /api/notifications
GET  /api/notifications/{id}
```

### Admin

```text
GET  /api/notifications/admin
```

`GET /api/notifications/admin` requires `ADMIN`.

## Verification

The stack was verified with:

```powershell
mvn -q test
npm.cmd run build
docker compose -f infra/docker-compose.yml up --build -d backend frontend
docker compose -f infra/docker-compose.yml ps
Invoke-WebRequest -UseBasicParsing http://localhost:3000/
Invoke-WebRequest -UseBasicParsing http://localhost:8080/actuator/health
```

Expected result:

- React production build succeeds.
- Spring Boot Maven test suite succeeds.
- PostgreSQL starts and passes health check.
- Redis starts and passes health check.
- Kafka starts and passes health check.
- Backend starts on port `8080`.
- Frontend starts on port `3000`.
- Frontend returns `200 OK`.
- Backend health endpoint returns `200 OK`.

## Senior Engineering Signals

- Separate frontend and backend projects.
- Docker Compose reproduces the full local environment.
- PostgreSQL is used for durable notification and user state.
- Kafka decouples API writes from worker delivery.
- Redis provides processing idempotency guards.
- JWTs are checked by a dedicated Spring Security filter.
- BCrypt protects stored passwords.
- Role-based authorization protects admin APIs.
- React route guards protect authenticated and admin pages.
- Shared frontend TypeScript models mirror API response shapes.
- Notification delivery is processed asynchronously.
- Retry state is persisted rather than stored only in memory.
- Scheduled notifications are promoted into Kafka when due.
- Channel adapters are separated behind a sender interface.
- Worker orchestration is separated from provider-specific senders.
- Domain state uses explicit delivery statuses.
- Dockerized frontend uses Nginx with SPA fallback and API proxy.

## Notes

This is a portfolio-grade local development system, not a hardened production messaging deployment.

Real production deployments should add TLS everywhere, centralized secret management, refresh-token rotation, device/session management, rate limiting, account lockout controls, provider credential vaulting, webhook signature validation, outbox-based event publishing, dead-letter queues, structured logs, distributed tracing, metrics dashboards, CI/CD, container image scanning, database backups, disaster recovery, and production-grade Kafka/PostgreSQL/Redis configurations.
