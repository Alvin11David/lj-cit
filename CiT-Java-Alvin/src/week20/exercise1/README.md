# Exercise 1: Name and Place the Tests

For each behaviour below: a sentence-style test name and the test type.

1. Behaviour: A book returned three days late is charged UGX 1,500 (use an illustrative rate of UGX 500 a day)
   - Test name: should charge UGX 1,500 when a book is returned three days late
   - Type: Unit test
   - Why: this is pure calculation/business logic and can be checked in isolation with no database, HTTP, or external services.

2. Behaviour: POST /books without a token returns 401
   - Test name: should return 401 when creating a book without an authentication token
   - Type: Integration test
   - Why: this checks the API endpoint and security rules working together in the web layer.

3. Behaviour: A member borrows a book, receives an SMS reminder, and returns it
   - Test name: should let a member borrow a book, receive an SMS reminder, and return the book successfully
   - Type: End-to-end test
   - Why: this covers a full user flow across multiple parts of the system, including the SMS side effect.

4. Behaviour: The registration number validator rejects "12345"
   - Test name: should reject "12345" as an invalid registration number
   - Type: Unit test
   - Why: this is a small validation rule that can be tested by itself.

5. Behaviour: GET /books/9999 returns 404 inside the response envelope
   - Test name: should return 404 inside the response envelope when getting a book that does not exist
   - Type: Integration test
   - Why: this checks the controller/API response behavior and the response envelope format together.
