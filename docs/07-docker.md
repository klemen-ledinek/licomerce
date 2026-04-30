# 07 — Docker & Why It Makes Sense Here

## The core problem Docker solves

> "It works on my machine"

Without Docker, running this app on another machine requires:
- Install Java 25 (exact version)
- Install Maven
- Install PostgreSQL (later)
- Create the database, set credentials
- Set environment variables
- Hope the OS behaves the same

With Docker, you ship the app **together with its entire environment**.
One command starts everything, on any machine, identically.

---

## What Docker actually is

**Image** — a snapshot of an OS + your app + all dependencies, frozen in time.
Think of it like a ZIP file of a fully configured computer.

**Container** — a running instance of an image.
Like opening that ZIP and running what's inside, isolated from the host machine.

**Dockerfile** — a recipe that describes how to build your image.

**docker-compose.yml** — defines multiple containers and how they connect.
For us: one container for Spring Boot, one for PostgreSQL.

---

## Why dockerize THIS app specifically

### 1. PostgreSQL with zero local install

Instead of installing Postgres on your machine (and managing it forever),
you run it in a container. Delete the container = Postgres is gone, cleanly.

```bash
# Start Postgres without installing it
docker run -e POSTGRES_PASSWORD=secret -p 5432:5432 postgres
```

### 2. The app + database start together

```bash
docker compose up
# → starts Spring Boot + PostgreSQL, wired together, in one command
```

### 3. Consistent environment everywhere

Your local machine, a friend's laptop, a Linux server in the cloud —
all run the exact same thing. No "works on my machine" bugs.

### 4. Easy to throw away and restart clean

```bash
docker compose down -v   # wipes everything including database data
docker compose up        # fresh start
```

Useful when learning — break things without consequences.

### 5. Production-ready from day one

The same `docker-compose.yml` (with small tweaks) runs in production.
No gap between dev and prod environments.

---

## The files we will need

### Dockerfile — packages the Spring Boot app

```dockerfile
# Stage 1: build the JAR
FROM maven:3.9-eclipse-temurin-21 AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
RUN mvn package -DskipTests

# Stage 2: run the JAR (smaller final image)
FROM eclipse-temurin:21-jre
WORKDIR /app
COPY --from=build /app/target/*.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
```

**Two-stage build explained:**
- Stage 1 uses a Maven image to compile and package the app into a JAR
- Stage 2 copies only the JAR into a smaller runtime image (no Maven, no source code)
- Result: a lean image ~200MB instead of ~600MB

### docker-compose.yml — wires app + database together

```yaml
services:

  app:
    build: .                        # build from our Dockerfile
    ports:
      - "8080:8080"                 # host:container
    environment:
      SPRING_DATASOURCE_URL: jdbc:postgresql://db:5432/licomerce
      SPRING_DATASOURCE_USERNAME: postgres
      SPRING_DATASOURCE_PASSWORD: secret
    depends_on:
      db:
        condition: service_healthy  # wait for Postgres to be ready
    volumes:
      - uploads:/app/uploads        # persist uploaded images

  db:
    image: postgres:16              # official Postgres image, no Dockerfile needed
    environment:
      POSTGRES_DB: licomerce
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: secret
    volumes:
      - pgdata:/var/lib/postgresql/data   # persist database data
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U postgres"]
      interval: 5s
      timeout: 5s
      retries: 5

volumes:
  pgdata:    # named volume — survives container restarts
  uploads:   # named volume — keeps uploaded images
```

**Key concepts:**
- `db` is the hostname Spring Boot uses to reach Postgres (Docker's internal network)
- `depends_on` with `service_healthy` ensures Postgres is ready before Spring Boot starts
- Named volumes (`pgdata`, `uploads`) persist data between restarts

---

## How environment variables override application.properties

Spring Boot reads environment variables and maps them to properties automatically:

```
SPRING_DATASOURCE_URL  →  spring.datasource.url
SPRING_DATASOURCE_USERNAME  →  spring.datasource.username
```

Underscores replace dots, all uppercase. This means:
- `application.properties` has your **local dev** settings (H2 or local Postgres)
- Docker Compose **overrides** those with production settings via env vars
- No code change needed between environments

---

## Why running Spring Boot IN Docker is suboptimal during development

Docker runs a pre-built JAR inside a container. It has no source files,
no compiler, no DevTools watching for changes. So every code change means:

```
Edit .java file
    ↓
Rebuild Docker image  ← Maven compiles + packages JAR (30–60 seconds)
    ↓
Restart container
    ↓
See result
```

Compare to running locally:

```
Edit .java file
    ↓
IDE compiles .class file (~instant)
    ↓
DevTools detects change, restarts app (~1–2 seconds)
    ↓
See result
```

DevTools hot reload simply does not work inside a container — the container
knows nothing about your source files or IDE.

**This is a development problem only.** In production, Docker is perfectly
fine (and recommended) for Spring Boot — there are no code changes happening,
just a stable JAR running reliably.

---

## The right split

| | Development | Production |
|---|---|---|
| **Spring Boot** | `mvn spring-boot:run` locally | Docker container ✅ |
| **Postgres** | Docker container ✅ | Docker container ✅ |
| **Hot reload** | Works ✅ | Not needed |
| **Feedback loop** | ~1 second | N/A |

Postgres has no "hot reload" concept — it is just a database. Docker is
ideal for it in both environments. Spring Boot only benefits from running
locally during active development.

---

## Recommended local dev workflow

```bash
# Terminal 1 — start only the database in Docker
docker compose up db

# Terminal 2 — run Spring Boot locally with hot reload
mvn spring-boot:run
```

Spring Boot connects to the Dockerized Postgres exactly like a locally
installed one. You get fast reload AND a real database with zero local install.

---

## What we will do when we add Postgres

1. Add JPA + Postgres driver to `pom.xml` (see `05-adding-database-later.md`)
2. Update `application.properties` for local connection
3. Add `Dockerfile` to the project root
4. Add `docker-compose.yml` to the project root
5. Run `docker compose up` — everything starts together

The app code changes minimally. Docker is purely infrastructure.
