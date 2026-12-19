# Library Platform

This repository runs the Library API platform with one command using Docker Compose.

## What is inside

- library-api/ - Spring Boot Library API (borrow/list loans, publishes Kafka loan-created events)
- notification-service/ - small Python service that listens to Kafka and logs loan events
- compose.yml - starts postgres, redis, kafka, library-api, notification-service
- init-db.sql - creates the loans table when Postgres starts for the first time
- .env.example - example environment values
- .env - local environment values (do not commit real secrets)

## What you need

- Docker Desktop (or Docker Engine + Docker Compose)

That is it. No local Java, Gradle, Postgres, Redis, or Kafka install needed.

## Run it

1. Copy env file (if needed):

    copy .env.example .env

2. Start everything:

    docker compose up -d --build

3. Check status:

    docker compose ps

4. Create a loan:

    curl -X POST http://localhost:8080/loans -H "Content-Type: application/json" -d "{\"loanId\":1,\"memberId\":\"m1\",\"bookId\":10,\"dueDate\":\"2026-12-30\"}"

5. Check API logs:

    docker compose logs library-api

6. Check notification service logs:

    docker compose logs notification-service

7. Stop:

    docker compose down

Use docker compose down -v if you also want to delete the Postgres volume.

## Fresh-clone test (what to watch for)

Ask a classmate to clone this repo and run only:

    docker compose up -d --build

While you only watch, note every problem they hit (missing Docker, wrong env file, port conflict, slow first build, etc.) and fix them in the repo/docs.

## Compare with Exercise 1

Exercise 1 (before Docker) needed:
- Git
- JDK 17+
- Gradle/wrapper knowledge
- A local Kafka broker running on localhost:9092
- Correct app config (Kafka bootstrap, topic/group, port 8080)
- Manual run command (gradlew bootRun)

Now:
- Docker
- One command: docker compose up -d --build

The setup is smaller, more repeatable, and easier for a teammate to run.
