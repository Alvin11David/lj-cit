# Week 19 - Docker and Docker Compose

This folder contains my Week 19 exercises for the Library API.

## Exercise 1 - What does your teammate need?
Lists everything needed to run the Library API before Docker (tools, versions, settings, secrets).
Folder: `exercise1/`

## Exercise 2 - A database in thirty seconds
Runs a Postgres 17 container with Docker, checks it, creates a table, inserts a row, then stops and removes it.
Folder: `exercise2/`

## Exercise 3 - Your first Dockerfile
Explains the Library API Dockerfile and `.dockerignore` line by line.
Folder: `exercise3/`

## Exercise 4 - Build, run, configure
Builds the Library API image, runs it with environment variables / `.env`, and shows how one image can run with different config.
Folder: `exercise4/`

## Exercise 5 - One command
Uses Docker Compose to start Postgres, Redis, Kafka, and the Library API together.
Folder: `exercise5/` (notes in this README and compose files in `CiT-Java-Alvin/`)

## Exercise 6 - Prove it survives
Tests what happens after docker compose down and down -v, and adds an API healthcheck.
Folder: `exercise6/`

Files in the Library API root (`CiT-Java-Alvin/`):
- `Dockerfile`
- `.dockerignore`
- `compose.yml`
- `.env.example`
- `.env` (local values, not committed)

Run:

    docker compose up -d --build
    docker compose ps

Test the API (borrow a book):

    curl -X POST http://localhost:8080/loans -H "Content-Type: application/json" -d "{\"loanId\":1,\"memberId\":\"m1\",\"bookId\":10,\"dueDate\":\"2026-12-30\"}"

Check logs:

    docker compose logs api
