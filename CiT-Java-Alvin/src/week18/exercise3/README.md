# Exercise 3: Prove an Index Works

## What was done
- Created local PostgreSQL database `exercise3` (PostgreSQL 18) and a `loans` table.
- Inserted 100,000 test loan rows using `generate_series`.
- Ran `EXPLAIN ANALYZE` on a `book_id` filter before and after adding an index.
- Recorded plans/times and compared results.
- Identified foreign-key columns and decided which need indexes.

SQL used: `exercise3_index_proof.sql`

## 8. Insert 100,000 test loans locally (`generate_series`)
```sql
DROP TABLE IF EXISTS loans;
CREATE TABLE loans (
    loan_id   BIGINT PRIMARY KEY,
    member_id VARCHAR(50) NOT NULL,
    book_id   BIGINT NOT NULL,
    due_date  DATE NOT NULL
);

INSERT INTO loans (loan_id, member_id, book_id, due_date)
SELECT
    gs AS loan_id,
    'M' || (1 + (random() * 1000)::int) AS member_id,
    (1 + (random() * 5000)::int)         AS book_id,
    CURRENT_DATE + ((random() * 60)::int) AS due_date
FROM generate_series(1, 100000) AS gs;
ANALYZE loans;
```

Result: `INSERT 0 100000` (100,000 rows).

## 9. `EXPLAIN ANALYZE` before index (filter by `book_id`)
Query:
```sql
EXPLAIN ANALYZE
SELECT * FROM loans WHERE book_id = 1234;
```

Recorded plan/time:
```text
Seq Scan on loans  (cost=0.00..1986.00 rows=20 width=24) (actual time=0.241..8.373 rows=26.00 loops=1)
  Filter: (book_id = 1234)
  Rows Removed by Filter: 99974
  Buffers: shared hit=736
Planning:
  Buffers: shared hit=69
Planning Time: 2.398 ms
Execution Time: 8.479 ms
```

## 10. Create `idx_loan_book_id`, run again, and compare
```sql
CREATE INDEX idx_loan_book_id ON loans(book_id);
ANALYZE loans;

EXPLAIN ANALYZE
SELECT * FROM loans WHERE book_id = 1234;
```

Recorded plan/time (after index):
```text
Bitmap Heap Scan on loans  (cost=4.45..74.81 rows=20 width=24) (actual time=0.752..0.806 rows=26.00 loops=1)
  Recheck Cond: (book_id = 1234)
  Heap Blocks: exact=26
  Buffers: shared hit=29 read=2
  ->  Bitmap Index Scan on idx_loan_book_id  (cost=0.00..4.44 rows=20 width=0) (actual time=0.682..0.682 rows=26.00 loops=1)
        Index Cond: (book_id = 1234)
        Index Searches: 1
        Buffers: shared hit=3 read=2
Planning:
  Buffers: shared hit=22 read=1
Planning Time: 2.034 ms
Execution Time: 1.978 ms
```

### Comparison
| Metric | Before index | After `idx_loan_book_id` |
|---|---:|---:|
| Plan | Sequential Scan (full table scan) | Bitmap Index Scan + Bitmap Heap Scan |
| Rows scanned/filtering | Scanned all rows; removed 99,974 by filter | Index found matching rows directly (26 rows) |
| Buffers | shared hit=736 | shared hit=29 read=2 |
| Execution time | 8.479 ms | 1.978 ms |

**Conclusion:** The index changed the plan from a sequential scan to an index scan and reduced execution time/buffer usage for the `book_id` filter.

## 11. Foreign-key columns and index decision
Assumed FK relationships for the library domain (`loans` table):

| FK column | References | Needs index? | Reason |
|---|---|---:|---|
| `loans.book_id` | `books.book_id` | Yes | Frequently filtered/joined (`WHERE book_id = ...`); EXPLAIN ANALYZE proved the index improves this query. |
| `loans.member_id` | `members.member_id` | Yes | Common lookups/joins (loans by member) and FK checks on member updates/deletes benefit from an index. |

Notes:
- PostgreSQL automatically indexes primary keys/unique constraints, but **does not** automatically create indexes for foreign-key columns.
- Index FK columns that are used in `WHERE`, `JOIN`, or referenced by parent-table updates/deletes to avoid sequential scans and lock contention.
- `loan_id` is the primary key, so it is already indexed.
