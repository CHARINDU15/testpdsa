# PDSA Game System

Web-based algorithm game system with a Spring Boot backend, React/Vite frontend, and SQLite persistence.

Implemented game modules:

- Minimum Cost Assignment
- Snake and Ladder
- Traffic Simulation
- Knight's Tour
- Sixteen Queens Puzzle

The viva-ready architecture and per-game algorithm notes are in [`docs/viva-ready-game-architecture.md`](docs/viva-ready-game-architecture.md).

## Run Backend

```bash
cd backend
mvn spring-boot:run
```

Backend default URL: `http://localhost:8080`

## Run Frontend

```bash
cd frontend
npm install
npm run dev
```

Frontend default URL: `http://localhost:5173`

## Run Tests

```bash
cd backend
mvn test

cd frontend
npm test
```

## Build Frontend

```bash
cd frontend
npm run build
```

## Database

SQLite schema is initialized from `backend/src/main/resources/db/migration`. The runtime database path is configured in `backend/src/main/resources/application.yml`.

