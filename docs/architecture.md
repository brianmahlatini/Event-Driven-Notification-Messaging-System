# Architecture

## Boundaries

The project is intentionally split into separate deployable concerns:

- `frontend`: browser application, route protection, role-aware UX.
- `backend`: REST API, authentication, persistence, scheduling, and workers.
- `infra`: local runtime dependencies and deployable service composition.

The frontend never talks directly to Kafka, Redis, or Postgres. It only calls the backend API.

## Event Flow

1. A user creates a notification through `POST /api/notifications`.
2. The backend persists the request in PostgreSQL.
3. Immediate notifications are published to Kafka.
4. Scheduled notifications remain in `SCHEDULED` state until the scheduler publishes them.
5. A Kafka listener dispatches the notification through the correct channel sender.
6. Successful sends become `SENT`.
7. Failures become `RETRY_PENDING` until retry budget is exhausted, then `FAILED`.

## Reliability Signals

- Durable notification state in PostgreSQL.
- Queue-based asynchronous processing with Kafka.
- Redis idempotency guard around worker processing.
- Retry state stored in the database, not only memory.
- Role-based access control at API and route level.
- Dockerized dependencies for consistent local execution.

## Current Sender Strategy

Email, SMS, and push senders are provider adapters with local mock implementations. They log successful delivery so the full event flow can be tested without external credentials. Production adapters can be added behind the same `NotificationSender` interface.
