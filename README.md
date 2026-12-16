# CarCare

![CI](https://github.com/fabiocf12/carcare/actions/workflows/ci.yml/badge.svg)

REST API to track the maintenance and costs of your vehicles. Each user registers, logs in and manages **only their own** cars and maintenance records.

**Live demo:** https://carcare-hk0t.onrender.com

> The demo runs on free tiers. After a period of inactivity the first request can take around a minute while the service wakes up.
> Demo data is public: use a throwaway email and password.

## Features

- Register and log in with email and password (BCrypt-hashed passwords, JWT authentication)
- Full CRUD for vehicles and their maintenance records
- Each user only sees and edits their own data (other users' resources return `404`)
- Registering a maintenance record with higher mileage updates the vehicle's current mileage (single transaction)
- Request validation with clear HTTP status codes (`400`, `401`, `404`, `409`)
- Database schema managed with versioned migrations
- View vehicle statistics (total maintenance costs, cost per km and yearly spending)

## Tech stack

| Area | Technology                                                 |
|---|------------------------------------------------------------|
| Language / framework | Java 21, Spring Boot 4                                     |
| Persistence | Spring Data JPA (Hibernate), PostgreSQL 16, Flyway         |
| Security | Spring Security, JWT (HS256, 1 hour expiry)                |
| Testing | JUnit 5, Mockito, Testcontainers                                          |
| Delivery | Docker (multi-stage build), Docker Compose, GitHub Actions |
| Hosting | Render (app), Neon (PostgreSQL)                            |

## Architecture

```
Request -> Controller (HTTP, validation) -> Service (business rules) -> Repository (Spring Data JPA) -> PostgreSQL
```

```
src/main/java/com/fabio/carcare
├── auth          registration and login
├── security      Spring Security and JWT configuration
├── user          user entity and repository
├── vehicle       vehicles
└── maintenance   maintenance records
```

```
git push --+-- GitHub Actions: build and tests
           |
           +-- Render: builds the Docker image --- connects to --- Neon (PostgreSQL)
```

## API overview

| Method | Endpoint | Description |
|---|---|---|
| POST | `/api/auth/register` | Create an account |
| POST | `/api/auth/login` | Get a JWT |
| GET | `/api/vehicles` | List your vehicles |
| POST | `/api/vehicles` | Create a vehicle |
| GET / PUT / DELETE | `/api/vehicles/{id}` | Read, update or delete a vehicle |
| GET | `/api/vehicles/{vehicleId}/maintenance-records` | List a vehicle's maintenance records |
| POST | `/api/vehicles/{vehicleId}/maintenance-records` | Add a maintenance record |
| GET / PUT / DELETE | `/api/maintenance-records/{id}` | Read, update or delete a record |
| GET | `/api/vehicles/{vehicleId}/stats` | Get vehicle maintenance statistics |
| GET | `/actuator/health` | Health check (public) |

Everything except `/api/auth/**` and `/actuator/health` requires the header `Authorization: Bearer <token>`.

### Quick try

```bash
BASE=https://carcare-hk0t.onrender.com

curl -X POST $BASE/api/auth/register -H "Content-Type: application/json" \
  -d '{"email":"you@example.com","password":"a-long-password"}'

curl -X POST $BASE/api/auth/login -H "Content-Type: application/json" \
  -d '{"email":"you@example.com","password":"a-long-password"}'
# -> {"token":"..."}

curl -X POST $BASE/api/vehicles -H "Content-Type: application/json" \
  -H "Authorization: Bearer <token>" \
  -d '{"brand":"BMW","model":"320d","year":2018,"plate":"AA-11-BB","fuelType":"Diesel","currentKm":95000}'
```

## Run it locally

Requirements: Docker (and JDK 21 if you want to run the app from your IDE).

1. Create a `.env` file in the project root (see `.env.example`) with a secret of at least 32 characters:
   ```
   JWT_SECRET=replace-with-a-long-random-string-of-at-least-32-chars
   ```
2. Start everything:
   ```bash
   docker compose up --build
   ```
3. The API is available at `http://localhost:8080`.

To run only the database and start the app from your IDE, use `docker compose up -d db` (PostgreSQL on port `5433`) and set `JWT_SECRET` in the run configuration.

### Configuration

| Variable | Description | Default |
|---|---|---|
| `DB_URL` | JDBC URL of the database | local Docker database |
| `DB_USER` / `DB_PASSWORD` | Database credentials | local Docker database |
| `JWT_SECRET` | Secret used to sign tokens (32+ characters) | none, the app will not start without it |
| `PORT` | HTTP port | `8080` |

## Tests and CI

```bash
./mvnw test
```

Unit tests cover the maintenance service business rules (mileage update, missing vehicle) using Mockito. Integration tests use Testcontainers to run against PostgreSQL and verify application behavior, including authentication, CRUD operations and data ownership. On every push, GitHub Actions builds the project and runs the tests. Deployment happens on Render, which builds the image from the `Dockerfile`.

## Design decisions

- **Entities are never exposed.** Controllers return dedicated response records, so internal fields (such as the vehicle owner and the password hash) never leak.
- **Ownership is enforced in queries**, not after loading data (for example `findByIdAndOwnerId`). A resource that belongs to someone else returns `404`, so its existence is not revealed.
- **Business rules live in services** with `@Transactional`. Creating a maintenance record and updating the vehicle's mileage succeed or fail together.
- **Editing a maintenance record does not change the vehicle's mileage.** Only registering a new one does.
- **Schema changes go through Flyway migrations**, never edited after they have been applied.
- **Stateless authentication.** No server-side sessions; the token carries the user id and expiry.

## Known limitations and roadmap

- License plates are unique across the whole system.
- No refresh tokens; tokens expire after one hour.
- Planned: service reminders by mileage or date.
