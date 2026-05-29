# Global Class Offering Booking System

Backend service for a global live-learning platform where teachers create class offerings in their own timezone and parents book complete offerings from another timezone.

## Project Overview

The service models:

- Courses such as Python Coding, Art Drawing Class, or Public Speaking.
- Offerings/sections such as Saturday Batch or Weekday Summer Camp.
- Sessions that belong to an offering.
- Parent bookings at the offering level, not the individual session level.

When a parent books an offering, every session in that offering becomes locked for that parent. Future bookings are rejected if any session overlaps with the parent's existing locked sessions.

## Tech Stack

- Java 17
- Spring Boot 3
- Spring Web
- Spring Data JPA
- Spring Validation
- PostgreSQL
- Flyway database migrations
- Springdoc OpenAPI / Swagger UI
- H2 for integration tests
- Docker and Docker Compose

## Repository Contents

- Source code: `src/main/java`
- Tests: `src/test/java`
- Database migration: `src/main/resources/db/migration/V1__init.sql`
- OpenAPI documentation: `openapi.yaml`
- Docker setup: `Dockerfile`, `docker-compose.yml`
- CI: `.github/workflows/ci.yml`

## Environment Variables

| Variable | Required | Default | Description |
| --- | --- | --- | --- |
| `DATABASE_URL` | No | `jdbc:postgresql://localhost:5432/booking_system` | JDBC URL for PostgreSQL |
| `DATABASE_USERNAME` | No | `postgres` | Database username |
| `DATABASE_PASSWORD` | No | `postgres` | Database password |

## Run Locally

### Option 1: Docker Compose

```bash
docker compose up --build
```

The API will be available at:

```text
http://localhost:8080
```

Swagger UI:

```text
http://localhost:8080/swagger-ui/index.html
```

### Option 2: Local PostgreSQL

Create a PostgreSQL database:

```sql
create database booking_system;
```

Run the application:

```bash
mvn spring-boot:run
```

Run tests:

```bash
mvn test
```

## API Documentation

Accepted API documentation formats are included in two ways:

- Static OpenAPI file: `openapi.yaml`
- Swagger UI endpoint when the app is running: `http://localhost:8080/swagger-ui/index.html`

## API Summary

### Teacher APIs

Create an offering:

```http
POST /api/teachers/offerings
Content-Type: application/json

{
  "teacherId": "11111111-1111-1111-1111-111111111111",
  "courseName": "Minecraft Coding",
  "courseDescription": "Beginner coding through games",
  "title": "Saturday Batch",
  "teacherTimezone": "Asia/Kolkata",
  "capacity": 8
}
```

Add a session using the offering's teacher timezone:

```http
POST /api/teachers/offerings/{offeringId}/sessions
Content-Type: application/json

{
  "startLocal": "2026-06-07T17:00:00",
  "endLocal": "2026-06-07T18:00:00"
}
```

Get teacher offerings:

```http
GET /api/teachers/{teacherId}/offerings
```

Get upcoming teacher sessions:

```http
GET /api/teachers/{teacherId}/sessions/upcoming
```

### Parent APIs

Get available offerings in the parent's timezone:

```http
GET /api/parents/offerings?timezone=America/New_York
```

Book a complete offering:

```http
POST /api/parents/offerings/{offeringId}/book?timezone=America/New_York
Content-Type: application/json

{
  "parentId": "22222222-2222-2222-2222-222222222222"
}
```

Get parent bookings:

```http
GET /api/parents/{parentId}/bookings?timezone=America/New_York
```

## Database Schema Overview

### `courses`

Stores course metadata.

Important columns:

- `id`
- `name`
- `description`

### `offerings`

Stores schedulable sections for courses.

Important columns:

- `id`
- `course_id`
- `teacher_id`
- `title`
- `teacher_timezone`
- `capacity`
- `booked_count`

### `sessions`

Stores actual meeting times for an offering.

Important columns:

- `id`
- `offering_id`
- `teacher_id`
- `start_time`
- `end_time`

### `bookings`

Stores parent bookings at the offering level.

Important columns:

- `id`
- `parent_id`
- `offering_id`
- `booked_at`

Constraint:

- `unique(parent_id, offering_id)` prevents duplicate booking of the same offering.

### `parent_booking_guards`

One row per parent, used as a transactional lock to serialize simultaneous booking attempts by the same parent.

### `parent_session_locks`

Stores one lock row per booked session for each parent. This table supports overlap detection across all future booking attempts.

Important columns:

- `parent_id`
- `session_id`
- `start_time`
- `end_time`

## Concurrency Handling Approach

Booking is handled inside a database transaction.

The service:

1. Creates and locks a `parent_booking_guards` row for the parent. This serializes concurrent booking attempts from the same parent.
2. Locks the target `offerings` row with `PESSIMISTIC_WRITE`. This serializes capacity updates when multiple parents book the same offering.
3. Rejects duplicate booking through the `bookings` unique constraint.
4. Checks the offering's sessions against existing `parent_session_locks`.
5. Inserts the booking and one session lock per booked session.

Overlap detection uses:

```sql
existing.start_time < candidate.end_time
and existing.end_time > candidate.start_time
```

This means adjacent sessions such as `5:00-6:00` and `6:00-7:00` are allowed.

## Timezone Handling Approach

- Teachers provide sessions as local date-times in the offering's IANA timezone, for example `Asia/Kolkata`.
- The service converts teacher local times to UTC instants and stores them in PostgreSQL as `timestamp with time zone`.
- Parents request schedules with their IANA timezone, for example `America/New_York`.
- Responses include both UTC instants and parent-local `startLocal` / `endLocal` values.
- Fixed offsets such as `+05:30` are avoided because they do not safely model daylight-saving rules.

## Assumptions

- Authentication and authorization are out of scope; IDs are passed directly in requests.
- A course is created while creating an offering to keep the assignment compact.
- Parents book an entire offering, and cancellation is out of scope.
- Capacity is tracked at the offering level.
- An offering must have at least one session before it can be booked.
- Session capacity is not tracked independently from offering capacity.

## Tests

Integration tests cover:

- Parent booking locks every session in the offering.
- Any overlapping session blocks a later offering booking.
- Parent timezone rendering.
- Duplicate booking rejection.
- Concurrent same-offering bookings cannot exceed capacity.

Run:

```bash
mvn test
```
