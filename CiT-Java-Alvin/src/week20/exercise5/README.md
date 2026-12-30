# Exercise 5: Follow One Loan

The code is in `library-platform/` (Library API and notification service).

## What changed

- Both services write ECS JSON logs.
- `CorrelationIdFilter` takes `X-Correlation-Id` from the request, or creates one.
  It only accepts letters, digits, `-` and `_` (up to 64), so a token pasted into the header is not logged.
- The id travels to Kafka as a header. Both consumers add it to their log lines as `correlationId`.
- Log lines hold loan, book and event ids. They do not hold the member id or the event payload.

## Run

    cd library-platform
    docker compose up -d --build

## Borrow in Postman

- `POST http://localhost:8080/loans`
- Header: `X-Correlation-Id: alvin-loan-001`
- Body (raw, JSON):

      {"loanId": 3001, "memberId": "m1", "bookId": 10, "dueDate": "2027-01-13"}

## Follow the loan

    docker compose logs | Select-String "alvin-loan-001"

Expect four lines:

| Service | Message |
|---|---|
| library-api | Loan saved |
| library-api | Loan event published |
| library-api (its own listener) | Received event_id=... |
| notification-service | Received event_id=..., loan_id=3001 |

## Check for tokens and phone numbers

This should print nothing:

    docker compose logs | Select-String "alvin-loan-001" | Select-String "Bearer|eyJ|Authorization|token|password|\+256|\b0[37]\d{8}\b"
