-- Exercise 3: Prove an Index Works
DROP TABLE IF EXISTS loans;

CREATE TABLE loans (
    loan_id   BIGINT PRIMARY KEY,
    member_id VARCHAR(50) NOT NULL,
    book_id   BIGINT NOT NULL,
    due_date  DATE NOT NULL
);

-- 8. Insert 100,000 test loans locally (generate_series helps)
INSERT INTO loans (loan_id, member_id, book_id, due_date)
SELECT
    gs AS loan_id,
    'M' || (1 + (random() * 1000)::int) AS member_id,
    (1 + (random() * 5000)::int)         AS book_id,
    CURRENT_DATE + ((random() * 60)::int) AS due_date
FROM generate_series(1, 100000) AS gs;
ANALYZE loans;

-- 9. EXPLAIN ANALYZE before index
EXPLAIN ANALYZE
SELECT * FROM loans WHERE book_id = 1234;

-- 10. Create index and compare
CREATE INDEX idx_loan_book_id ON loans(book_id);
ANALYZE loans;

EXPLAIN ANALYZE
SELECT * FROM loans WHERE book_id = 1234;
