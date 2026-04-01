# Voting App

Spring Boot 4 REST API for multi-election vote registration.  
**Stack:** Java 25 · Spring Boot 4.0.5 · MongoDB · Caffeine cache · springdoc OpenAPI

---

## API Overview

| Controller | Base path | Responsibility |
|---|---|---|
| `ElectionController` | `/elections` | Election CRUD, results, candidate lists, name search |
| `CandidateController` | `/candidates` | Candidate CRUD |
| `VoterController` | `/voters` | Voter CRUD, status update, list elections, cast vote |

Interactive docs: **[http://localhost:8090/swagger-ui.html](http://localhost:8090/swagger-ui.html)**

---

## Prerequisites

| Tool | Version |
|---|---|
| Docker | 24 + |
| Docker Compose | v2 (bundled with Docker Desktop) |
| JDK (local dev only) | 25 |
| Maven (local dev only) | 3.9 + (or use `./mvnw`) |

---

## Getting Started

### 1. Clone the Repository

```bash
git clone https://github.com/upskill2/voting-app.git
cd voting-app
```

### 2. Open Terminal and Navigate to Project

**macOS / Linux:**
```bash
# Open Terminal app
# Navigate to project directory
cd /path/to/voting-app
```

**Windows:**
```bash
# Open Command Prompt or PowerShell
# Navigate to project directory
cd C:\path\to\voting-app
```

**From IDE (IntelliJ IDEA, VS Code, etc.):**
- Open the project folder
- Use the built-in terminal: `View → Terminal` or `Ctrl+` / `Cmd+`

### 3. Verify You're in the Right Directory

```bash
# Should list pom.xml, Dockerfile, docker-compose.yml, etc.
ls -la

# Or on Windows:
dir
```

---

## Running with Docker Compose (recommended)

Starts the application **and** a MongoDB instance with a single command — no local JDK or MongoDB required.

```bash
# 1. Build the image and start all services
docker compose up --build

# 2. Open Swagger UI
open http://localhost:8090/swagger-ui.html

# 3. Stop and remove containers
docker compose down

# 4. Stop and also remove the persisted MongoDB volume
docker compose down -v
```

**Note:** MongoDB is exposed on `localhost:27018` (not 27017) to avoid conflicts with existing local MongoDB instances.

Environment variables injected by `docker-compose.yml`:

| Variable | Value |
|---|---|
| `SPRING_DATA_MONGODB_URI` | `mongodb://mongodb:27017/elections_app` |
| `SPRING_DATA_MONGODB_AUTO_INDEX_CREATION` | `true` |

---

## Building the Docker Image

### Option A — Dockerfile (multi-stage, manual)

```bash
# Build
docker build -t voting-app:latest .

# Run (requires a reachable MongoDB)
docker run -p 8090:8090 \
  -e SPRING_DATA_MONGODB_URI=mongodb://host.docker.internal:27017/elections_app \
  voting-app:latest
```

### Option B — Spring Boot Maven Plugin (Cloud Native Buildpacks)

```bash
# Requires Docker daemon to be running
./mvnw spring-boot:build-image

# Image is tagged as voting-app:0.0.1-SNAPSHOT
docker run -p 8090:8090 \
  -e SPRING_DATA_MONGODB_URI=mongodb://host.docker.internal:27017/elections_app \
  voting-app:0.0.1-SNAPSHOT
```

---

## Local Development (without Docker)

```bash
# Requires MongoDB on localhost:27017

# Compile
./mvnw compile

# Run
./mvnw spring-boot:run

# Open Swagger
open http://localhost:8090/swagger-ui.html
```

---

## Running Tests

Tests use **Testcontainers** — Docker must be running.

```bash
./mvnw test
```

---

## Key Endpoints

### Voters
| Method | Path | Description |
|---|---|---|
| `POST` | `/voters` | Create voter |
| `GET` | `/voters` | List voters (paginated) |
| `PATCH` | `/voters/{id}` | Block / unblock voter `{"blocked": true}` |
| `GET` | `/voters/{voterId}/elections` | List elections with `hasVoted` flag |
| `POST` | `/voters/{voterId}/votes` | Cast vote `{"electionId","candidateId","voteType"}` |

### Elections
| Method | Path | Description |
|---|---|---|
| `POST` | `/elections` | Create election |
| `PUT` | `/elections/{id}` | Update name, status, candidateIds |
| `DELETE` | `/elections/{id}` | Delete election |
| `GET` | `/elections/{id}/results` | Per-candidate vote tally |
| `GET` | `/elections/search?name=x` | Partial name search (optional `voterId`) |
| `GET` | `/elections/{id}/candidates` | List candidates for an election |

### Candidates
| Method | Path | Description |
|---|---|---|
| `POST` | `/candidates` | Create candidate |
| `GET` | `/candidates` | List candidates (paginated) |
| `PUT` | `/candidates/{id}` | Update candidate |
| `DELETE` | `/candidates/{id}` | Delete candidate |

---

## Project Structure

```
src/main/java/com/voting/app/
  config/        MongoConfig (@EnableMongoAuditing, MongoClient beans)
  controller/    ElectionController, CandidateController, VoterController
  domain/        Election, ElectionCandidate, Candidate, Voter, VoteType, ElectionStatus
  dto/           request/, response/ records
  exception/     Domain exceptions
  handler/       GlobalExceptionHandler (@RestControllerAdvice)
  mapper/        ElectionMapper, CandidateMapper, VoterMapper
  repository/    ElectionRepository, CandidateRepository, VoterRepository
  service/       interfaces + impl/
  cache/         CacheService (Caffeine, sync, TTL-based eviction)
```

