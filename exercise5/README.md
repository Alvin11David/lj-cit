# Exercise 5 — Kafka Events

## library.loan-created

Published whenever a member borrows a book via `POST /loans`.

- **Topic Name:** `library.loan-created`
- **Partitions:** 3 (Replication Factor: 1)
- **Message Key:** `member_id` (UUID string) — ensures all loan events for the same member are routed to the same partition and processed in strict order.
- **Headers:**
  - `X-Correlation-Id`: UUID string generated per request for end-to-end distributed tracing.
- **Consumer Groups:**
  - `notification-service`: Listens to `library.loan-created` to trigger member SMS notifications.

### Payload Schema (JSON)

```json
{
  "event_id": "7d0c2e5a-1b3f-4d8e-9a61-2f4c8b7e1d90",
  "event_type": "LOAN_CREATED",
  "occurred_at": "2026-10-21T09:15:00Z",
  "data": {
    "loan_id": 1042,
    "member_id": "f3a1c9e2-7b4d-4c1a-9e55-2d8b6a0c1f77",
    "book_id": 77,
    "due_date": "2026-11-04"
  }
}
```

## Field Descriptions

| Field | Type | Description |
|---|---|---|
| `event_id` | String (UUID) | Unique identifier for this specific event instance (used for idempotency). |
| `event_type` | String | Event discriminator (`LOAN_CREATED`). |
| `occurred_at` | String (ISO-8601 UTC) | Timestamp when the loan event was created. |
| `data.loan_id` | Long | Unique database ID of the created loan record. |
| `data.member_id` | String (UUID) | ID of the member borrowing the book (also used as the Kafka partition key). |
| `data.book_id` | Long | ID of the borrowed book. |
| `data.due_date` | String (YYYY-MM-DD) | Date the borrowed book is due to be returned. |
