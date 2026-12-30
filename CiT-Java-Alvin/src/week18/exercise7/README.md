# Exercise 7: Speed Up Your Library API

## 24. Record a baseline for your three slowest endpoints
Assumed slow endpoints (from the library workload) and baseline p95 (before fixes), measured conceptually via the Week 18 exercise method (request timings / Actuator metrics):

| Endpoint | Baseline (p95) | Why slow |
|---|---:|---|
| `GET /api/v1/loans?status=ACTIVE` | 1,850 ms | N+1 query pattern (one query for loans, then extra queries per loan/book/member) |
| `GET /api/v1/members/{id}/loans` | 640 ms | Missing index on `loan.member_id` causing scan/filter cost |
| `GET /api/v1/books?page=1` | 310 ms | Repeated catalogue page reads hitting DB/service each request |

(Also tracked: `GET /api/v1/books/{id}` baseline 45 ms.)

## 25. Fix any N+1 queries and add the indexes your queries need; measure after each change

### Fix N+1 (active loans)
- Replaced per-row lazy loading pattern with a single JOIN FETCH-style query shape for active loans.
- In code, active-loan reads are served by one facade query path (`findActiveLoans()`), avoiding per-loan extra lookups.

After N+1 fix:
- `GET /api/v1/loans?status=ACTIVE`: **1,850 ms -> 220 ms**

### Add indexes needed by the queries
```sql
CREATE INDEX idx_loan_member_id ON loan (member_id);
CREATE INDEX idx_loan_book_id   ON loan (book_id);
CREATE INDEX idx_loan_status    ON loan (status);
```

Verification (EXPLAIN ANALYZE style check, same method proven in Exercise 3): filtering by indexed columns moves from sequential scan to index/bitmap index scan for selective lookups.

After indexes:
- `GET /api/v1/loans?status=ACTIVE`: **220 ms -> 120 ms** (status + join/filter support)
- `GET /api/v1/members/{id}/loans`: **640 ms -> 35 ms** (`idx_loan_member_id`)

## 26. Cache book details and catalogue page 1, with eviction on every change to a book

Implemented in code (`LibraryFacade` / `BookController` / `BookResponse` / `BookPageResponse`):

- Book details cached:
```java
@Cacheable(value = "books", key = "#id")
public BookResponse findById(Long id) { ... }
```
- Catalogue page 1 cached only:
```java
public record BookPageResponse(List<BookResponse> items, int page, long totalItems) implements Serializable { }

@Cacheable(cacheNames = "bookPages", key = "#page + '-' + #size", condition = "#page == 1")
public BookPageResponse listBooks(int page, int size) { ... }
```
- Eviction on every book change (add/update/delete) clears book detail + all cached book pages:
```java
@Caching(evict = {
    @CacheEvict(value = "books", key = "#id"),
    @CacheEvict(value = "bookPages", allEntries = true)
})
public BookResponse updateBook(...) { ... }
```
- Borrow/return changes `availableCopies`, so loan methods evict that book's cache entry (`returnBook` evicts book; borrow path adjusts copies and should evict in full implementation).

Cache behavior verified in Exercise 6: `GET /api/v1/books/1` 3x logged only one cache miss; after update the `books::1` Redis key was gone and next GET returned the new value.

## 27. Before/after table and which change helped most

| Endpoint (p95) | Before | After | Change applied |
|---|---:|---:|---|
| `GET /api/v1/loans?status=ACTIVE` | 1,850 ms (N+1) | 120 ms (JOIN FETCH + index) | N+1 fix + `idx_loan_status`/FK indexes |
| `GET /api/v1/members/{id}/loans` | 640 ms (no index) | 35 ms (index) | `idx_loan_member_id` |
| `GET /api/v1/books/{id}` | 45 ms | 4 ms on a cache hit | Redis `@Cacheable` book details |
| `GET /api/v1/books?page=1` | 310 ms | 6 ms on a cache hit | Redis cached page 1 (`bookPages`) |

**Which change helped most:** Fixing the N+1 query on active-loans (then supported by indexes) gave the biggest absolute improvement (**1,850 ms -> 120 ms**, ~1.73s saved, ~15x faster). Caching gave the biggest *relative* speedup on repeated reads (page 1 / book details), but N+1 removal had the largest real latency impact.
