# BillTracker

A full-stack bill management application designed to help users organize bills, track payments, manage recurring expenses, and visualize upcoming due dates.

BillTracker is being developed as a portfolio project using a microservices architecture, with a focus on secure authentication, account-specific data, and maintainable backend services.

## Tech Stack

### Frontend
- React
- TypeScript
- Vite
- CSS

### Backend
- Java 25
- Spring Boot
- Spring Security
- Spring Data JPA
- Spring OAuth2 Resource Server
- JSON Web Tokens (JWT)
- Maven

### Database & Infrastructure
- PostgreSQL 18
- Flyway database migrations
- Docker
- Docker Compose

## Architecture

BillTracker uses a microservices architecture in which each service is responsible for a specific area of functionality and manages its own database.

```text
                    React + TypeScript
                       Frontend
                           |
                           |
              +------------+------------+
              |            |            |
              v            v            v
        Identity       Bill         Payment
        Service       Service       Service
              |            |            |
              v            v            v
          Identity       Bills       Payments
          Database     Database     Database
```

### Services

| Service | Responsibility | Status |
|---|---|---|
| Identity Service | User registration, authentication, password hashing, and JWT issuance and validation. | Implemented |
| Bill Service | Bill management, categories, recurring schedules, and due dates. | Scaffolded |
| Payment Service | Payment records and payment history. | Scaffolded |

Each service owns its database. Services will communicate through APIs rather than accessing one another's databases directly.

## Features

### Implemented

- User registration and login.
- Password hashing using BCrypt.
- JWT-based authentication.
- Stateless authentication with Spring Security.
- Case-insensitive email uniqueness.
- Request validation.
- Centralized API exception handling.
- Separate PostgreSQL databases for each backend service.
- Flyway database migrations.

### Planned

- Create, edit, and delete bills.
- Custom bill categories with user-selected colors.
- Recurring bills and automatically generated bill occurrences.
- Track payment status and payment history.
- Calendar view of upcoming and overdue bills.
- List view with filtering and sorting.
- Dashboard summarizing upcoming bills and expenses.
- Account-specific data isolation.
- Responsive frontend.

## Project Structure

```text
BillTracker/
├── client/
│   └── billtracker-web/
│
├── services/
│   ├── identity-service/
│   ├── bill-service/
│   └── payment-service/
│
├── infrastructure/
│   └── docker/
│       ├── docker-compose.yml
│       └── postgres/
│           └── init/
│
├── .env.example
├── .gitignore
└── README.md
```

## Getting Started

### Prerequisites

- Git
- Java 25
- Node.js and npm
- Docker Desktop with WSL integration, or Docker Engine with Docker Compose
- PostgreSQL runs through Docker; a separate local PostgreSQL installation is not required.

### 1. Clone the repository

```bash
git clone https://github.com/sarahHarvey0369/BillTracker.git
cd BillTracker
```

### 2. Configure environment variables

Copy the example environment file:

```bash
cp .env.example .env
```

Generate a JWT secret:

```bash
openssl rand -base64 32
```

Update `.env` with your own local database password and generated JWT secret.

Never commit `.env` or share its contents.

### 3. Start PostgreSQL

The Docker Compose configuration uses an external named volume. Create it if it does not already exist:

```bash
docker volume create docker_postgres_data
```

Start the database:

```bash
docker compose --env-file .env \
  -f infrastructure/docker/docker-compose.yml up -d
```

The initialization script creates the BillTracker bills and payments databases.

The identity database must also exist. For a fresh setup, create it with:

```bash
docker exec billtracker-postgres \
  psql -U billtracker -d postgres \
  -c "CREATE DATABASE billtracker_identity;"
```

If it already exists, PostgreSQL will report that the database exists.

### 4. Start the Identity Service

Load the environment variables from the project root:

```bash
set -a
source .env
set +a
```

Navigate to the service:

```bash
cd services/identity-service
```

Start the application:

```bash
./mvnw spring-boot:run
```

The Identity Service runs at:

```text
http://localhost:8081
```

Flyway automatically applies database migrations when the service starts.

### 5. Start the frontend

In a separate terminal:

```bash
cd ~/projects/BillTracker/client/billtracker-web
npm install
npm run dev
```

The Vite development server normally runs at:

```text
http://localhost:5173
```

The frontend is currently a development scaffold; application features and service integration are still in progress.

## Identity API

The Identity Service currently exposes the following endpoints:

| Method | Endpoint | Description | Authentication |
|---|---|---|---|
| POST | `/api/auth/register` | Register a new user | Public |
| POST | `/api/auth/login` | Authenticate a user and receive a JWT | Public |
| GET | `/actuator/health` | Application health check | Public |
| GET | `/actuator/info` | Application information | Required |

### Registration Example

```http
POST /api/auth/register
Content-Type: application/json
```

```json
{
  "firstName": "Jane",
  "lastName": "Doe",
  "email": "jane@example.com",
  "password": "ExamplePassword123!"
}
```

### Login Example

```http
POST /api/auth/login
Content-Type: application/json
```

```json
{
  "email": "jane@example.com",
  "password": "ExamplePassword123!"
}
```

A successful login returns user information and a signed JWT access token.

Access tokens currently have a 15-minute expiration.

## Database Management

Each microservice maintains its own PostgreSQL database:

| Database | Owner |
|---|---|
| `billtracker_identity` | Identity Service |
| `billtracker_bills` | Bill Service |
| `billtracker_payments` | Payment Service |

Flyway manages schema changes through versioned SQL migration files.

Migration files are immutable after being applied. Future schema changes should be introduced through new migration files.

## Development Notes

- Backend services use independent Maven projects and Maven wrappers.
- Frontend dependencies are managed through npm.
- Environment-specific configuration is provided through environment variables.
- Database credentials and JWT signing secrets are excluded from version control.
- Each service is designed to own its data and expose functionality through APIs.

## Roadmap

- [x] Initialize project structure and development infrastructure.
- [x] Configure PostgreSQL databases.
- [x] Implement Identity Service registration and authentication.
- [x] Implement JWT issuance and validation.
- [x] Add centralized exception handling and request validation.
- [ ] Complete Identity Service security configuration and automated tests.
- [ ] Implement Bill Service database schema and APIs.
- [ ] Implement custom bill categories and category colors.
- [ ] Implement recurring bill schedules and occurrences.
- [ ] Implement Payment Service.
- [ ] Build frontend authentication and application layout.
- [ ] Implement bill list, calendar, and dashboard views.
- [ ] Integrate frontend with backend services.
- [ ] Add API Gateway and additional supporting services.

---

**Status:** Active development

**Repository:** [github.com/sarahHarvey0369/BillTracker](https://github.com/sarahHarvey0369/BillTracker)