# MyKare Healthcare Appointment Platform

Production-style assignment project with a Spring Boot API, Python RabbitMQ worker, Postgres persistence, JWT auth, Swagger docs, and a Vite UI.

## Architecture

- `backend`: Spring Boot 3 API for auth, appointments, slots, logs, JWT security, and RabbitMQ event publishing.
- `worker`: Python service that consumes `appointments.notifications`, simulates notification delivery, and updates processing status.
- `frontend`: Vite React UI for registration/login, slot browsing, booking, cancellation, and visual processing history.
- `docker-compose.yml`: Postgres, RabbitMQ, backend, worker, and frontend.

## Main Workflow

1. User registers or logs in from the UI.
2. UI fetches available doctor slots from Spring Boot.
3. User books an appointment.
4. Spring Boot stores the appointment, prevents duplicate active bookings with a database uniqueness constraint, writes logs, and publishes a RabbitMQ event.
5. Python worker consumes the event, sends a simulated notification, and patches processing status back to Spring Boot.
6. UI polls appointment history and shows status changes.

## Run With Docker

```bash
docker compose up --build
```

Then open:

- UI: http://localhost:5173
- API: http://localhost:8080
- Swagger: http://localhost:8080/swagger-ui.html
- RabbitMQ management: http://localhost:15672 (`guest` / `guest`)

## Run Services Manually

Backend:

```bash
cd backend
mvn spring-boot:run
```

Worker:

```bash
cd worker
python -m venv .venv
.venv\Scripts\activate
pip install -r requirements.txt
python worker.py
```

Frontend:

```bash
cd frontend
npm install
npm run dev
```

## API Summary

- `POST /api/auth/register`
- `POST /api/auth/login`
- `GET /api/slots?doctorId=doc-1`
- `POST /api/appointments`
- `POST /api/appointments/{id}/cancel`
- `GET /api/appointments`
- `PATCH /api/internal/appointments/{id}/processing-status`

Swagger is available at `/swagger-ui.html` when the backend is running.

## Database Schema

The schema is documented in [docs/schema.sql](docs/schema.sql). Hibernate also creates/updates tables automatically for local development.

## Concurrency and Duplicate Booking

The backend checks slot availability before booking and also enforces a database-level unique constraint on `(doctor_id, slot_start, active_booking)`. Active bookings store `active_booking = true`; cancelled bookings store `NULL`, which allows a slot to be rebooked later while still protecting active duplicates. If two requests race for the same active slot, only one insert succeeds and the other receives `409 Conflict`.

## Environment Variables

- `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`
- `RABBITMQ_HOST`, `RABBITMQ_PORT`, `RABBITMQ_USERNAME`, `RABBITMQ_PASSWORD`
- `JWT_SECRET`, `JWT_TTL_MINUTES`
- `BACKEND_URL`, `QUEUE_NAME` for the Python worker
- `VITE_API_URL` for the frontend during local Vite development

## Notes for Submission

Suggested demo path: register, fetch slots, book a slot, watch status change from notification pending to sent, cancel the appointment, and show RabbitMQ/Swagger briefly.
