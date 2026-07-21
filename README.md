# User and Task Management System

A full-stack system where users log in with different roles (**Admin** and **User**), manage tasks, and perform role-based actions.

| Layer    | Tech                                                                     |
| -------- | ------------------------------------------------------------------------ |
| Frontend | Angular 22 (standalone components, signals), Bootstrap 5, Bootstrap Icons |
| Backend  | Spring Boot 3.5.x (Java 17), Spring Security (JWT), Spring Data JPA       |
| Database | **MariaDB** (see below)                                                   |

## Database choice

**MariaDB** was chosen (over embedded H2) for a production-like environment. It runs on `localhost:3306`, database `task_management_db`, and the schema is owned by the SQL scripts in [`backend/database/`](backend/database/); Hibernate only validates it (`ddl-auto=validate`), never generates it.

## Prerequisites

- Java 17+
- Node.js 22+ and npm
- Docker for MariaDB, or your own MariaDB server on `localhost:3306`

## Getting started

### 1. Start MariaDB and build the database

With Docker:

```bash
docker compose -f docker-compose.mariadb.yml up -d
```

This starts MariaDB with root password `abcd1234`. Then build the schema and load the demo data:

```bash
docker exec -i mariadb mariadb -uroot -pabcd1234 < backend/database/create_database.sql
docker exec -i mariadb mariadb -uroot -pabcd1234 < backend/database/seed_data.sql
```

Using your own MariaDB server instead of Docker:

```bash
mariadb -h 127.0.0.1 -P 3306 -u root -p < backend/database/create_database.sql
mariadb -h 127.0.0.1 -P 3306 -u root -p < backend/database/seed_data.sql
```

> `create_database.sql` drops and rebuilds `task_management_db` with all tables; `seed_data.sql` loads the demo users, tasks, comments, and activity history. Re-running both resets the database to a clean demo state at any time.

### 2. Run the backend

```bash
cd backend
./mvnw spring-boot:run
```

Starts on `http://localhost:8080` with the `dev` profile (`src/main/resources/application-dev.properties`: MariaDB connection, `root` / `abcd1234`).

### 3. Run the frontend

```bash
cd frontend
npm install
npm start
```

Starts on `http://localhost:4200`; `/api/**` requests are proxied to the backend (`proxy.conf.json`).

### 4. Sign in

Open `http://localhost:4200` in your browser and log in with one of the demo accounts below. Admins land on the dashboard, regular users on their task list.

## Demo credentials

| Username      | Password    | Role  | Notes                          |
| ------------- | ----------- | ----- | ------------------------------ |
| `admin`       | `Admin@123` | ADMIN | Full access                    |
| `john.doe`    | `User@123`  | USER  | Has assigned tasks             |
| `sara.ahmed`  | `User@123`  | USER  | Has assigned tasks             |
| `omar.khalil` | `User@123`  | USER  | Has assigned tasks             |
| `lina.saleh`  | `User@123`  | USER  | **Inactive**, login is denied  |

## Features

- **JWT authentication**: short-lived access token (15 min) + rotating refresh tokens (hashed at rest, revoked on logout/deactivation/password change); role-based redirect after login.
- **Admin**: user management (search/filter by name, role, status; create/edit; soft delete = deactivate), task management (CRUD, assign to active users), dashboard statistics, full activity log.
- **User**: sees only their assigned tasks, updates task status, comments on their tasks.
- **Comments**: flat chronological thread per task with author and timestamp (admin: any task; user: own tasks).
- **Profile**: any user edits their name/email (unique) and changes their password (current password required, strong-password policy); a password change signs you out everywhere.
- **Security**: all rules enforced server-side (401/403 JSON errors); BCrypt password hashing; CORS restricted to the Angular origin.
- **Audit trail**: login/logout, task create/update/status/delete, and user management events, visible to Admin newest-first.

## Verification

```bash
cd backend && ./mvnw clean compile   # backend compile check
cd frontend && npm run build         # production build
cd frontend && npm run format:check  # Prettier
```

## Project structure

```
task-management-system/
├── backend/                  # Spring Boot 3.5.x (Maven)
│   ├── database/             # SQL scripts (schema + demo data)
│   └── src/main/java/com/taskmanagement/
│       ├── controller/       # REST controllers (/api/**)
│       ├── dto/              # Request/response records + validation
│       ├── entity/           # JPA entities (User, Task, Comment, ActivityLog, RefreshToken)
│       ├── repository/       # Spring Data JPA repositories
│       ├── service/          # Business logic, ownership rules, activity events
│       ├── security/         # JWT service/filter, security config, principal
│       └── exception/        # ApiError contract + global handler
├── frontend/                 # Angular 22
│   └── src/app/
│       ├── core/             # models, API services, auth, guards, interceptor
│       ├── features/         # auth, dashboard, users, tasks, profile
│       └── shared/           # navbar, status badge
├── docker-compose.mariadb.yml # MariaDB only (backend/frontend run locally)
└── .vscode/                  # Workspace settings (format on save, Prettier)
```
