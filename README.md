# Spring Boot + MySQL + Docker Demo

## A quick story: why this project exists

Imagine this:

- You build a Spring Boot app on your laptop.
- It works perfectly for you.
- A teammate runs the same code and gets database errors because their local setup is different.

This project shows how Docker helps solve that problem.

The goal is to demonstrate, in a beginner-friendly way, how to:

1. Run a Spring Boot app with MySQL on your local machine.
2. Package the app in Docker.
3. Run app + database together using Docker Compose.
4. Keep database data safe using Docker volumes.

---

## What this project is

This is a simple Spring Boot REST API for managing users.

From the code:

- Base URL: `/users`
- `POST /users` -> create a user
- `GET /users` -> list all users

Main technologies used:

- Spring Boot (web + data JPA)
- MySQL
- Maven
- Docker
- Docker Compose

---

## Beginner concepts first

### What is Spring Boot?

Spring Boot is a Java framework that helps you build backend apps quickly.
It gives you sensible defaults so you can focus on business logic.

In this project, Spring Boot:

- Starts the web server
- Exposes REST endpoints
- Connects to MySQL using JPA

### What is MySQL?

MySQL is a relational database (data stored in tables).
This app stores user records in MySQL.

### What is Docker?

Docker lets you package an app and everything it needs into a **container**.
A container runs the same way on different machines.

Think of a container like a sealed lunchbox:

- Your app is inside
- Its runtime is inside
- It behaves consistently anywhere Docker runs

### What is Docker Compose?

Docker Compose runs multiple containers together from one file.
Here, it runs:

- `app` (Spring Boot)
- `db` (MySQL)

### What is a Docker volume?

A volume stores data outside the container lifecycle.
If a database container is deleted, data in a named volume can still remain.

In this project, the volume is:

- `db_data` mapped to `/var/lib/mysql` in the MySQL container

---

## Project files and what they mean

### `Dockerfile`

This file describes how to build the app image.

Current flow:

1. Use Java base image (`eclipse-temurin:25-jdk-alpine`)
2. Set working directory `/app`
3. Copy built JAR from `target/*.jar`
4. Start app with Docker profile:
    - `--spring.profiles.active=docker`

### `docker-compose.yaml`

This file defines multi-container setup.

It contains:

- `app` service
    - Builds image from project folder
    - Exposes port `8080`
    - Depends on `db`
- `db` service
    - Uses `mysql:latest`
    - Sets root password and database name
    - Uses volume `db_data`

If you want to use your own MySQL password in Docker too, you can change the password here and in
`application-docker.properties`. The important thing is that both places use the same password.

### `application.properties`

Used for local run (outside Docker).
Important detail:

- Database host is `localhost`.

### `application-docker.properties`

Used when app runs in Docker profile.
Important detail:

- Database host is `db` (service name from Compose), not `localhost`.

Why this matters:

- Inside Docker Compose network, containers talk using service names.

---

## Run locally (Spring Boot + local MySQL)

### 1) Start MySQL locally

You need a local MySQL server running on port `3306`.

The app uses these example values in `src/main/resources/application.properties`:

- DB: `springdockerdb`
- User: `root`
- Password: `pinky@123`

Yes, for local execution you can use your own MySQL password. If you change it, update `spring.datasource.password` in
`application.properties` so the app can connect.

In simple words:

- Your MySQL password and the Spring Boot password must match
- The exact value does not matter, as long as both sides use the same one

### 2) Build and run the app

Use Maven Wrapper from project root:

```powershell
.\mvnw.cmd clean package
.\mvnw.cmd spring-boot:run
```

### 3) Test the API

Create a user:

```powershell
curl -X POST "http://localhost:8080/users" -H "Content-Type: application/json" -d "{\"name\":\"Alice\",\"email\":\"alice@example.com\"}"
```

Get all users:

```powershell
curl "http://localhost:8080/users"
```

---

## Run with Docker Compose (app + MySQL)

### 1) Build the JAR first

The Dockerfile copies from `target/*.jar`, so build first:

```powershell
.\mvnw.cmd clean package
```

### 2) Start containers

```powershell
docker compose up --build
```

What happens here:

- Docker builds app image from `Dockerfile`
- MySQL container starts
- App container starts and uses `application-docker.properties`

### 3) Access the app

- API: `http://localhost:8080/users`

### 4) Stop containers

```powershell
docker compose down
```

### 5) Stop and remove containers + network + volume (danger: deletes DB data)

```powershell
docker compose down -v
```

---

## Volumes explained with this project

In `docker-compose.yaml`:

```yaml
volumes:
  db_data:
```

And in MySQL service:

```yaml
volumes:
  - db_data:/var/lib/mysql
```

Meaning:

- MySQL files are stored in `db_data`
- Recreating the `db` container does not automatically wipe data
- Data is removed only if volume is removed (for example `docker compose down -v`)

---

## Common beginner mistakes

- Forgetting to build JAR before `docker compose up --build`
- Using `localhost` as DB host inside Docker app (should be `db`)
- Port conflict on `8080` or `3306`
- Forgetting that `down -v` removes database data

---

## Helpful commands

```powershell
# See running containers
docker ps

# View logs from all services
docker compose logs

# View logs from app service only
docker compose logs app

# Rebuild and restart cleanly
docker compose down
docker compose up --build
```

---

## Final takeaway

This project demonstrates a common real-world workflow:

1. Build a Spring Boot app.
2. Connect it to MySQL.
3. Containerize it with Docker.
4. Run complete environment with Docker Compose.
5. Persist database data using volumes.

If you understand this flow, you already know the foundation for shipping many backend apps in a reliable way.


