# Exercise 3: Cover the Error Paths

Integration tests with MockMvc and Testcontainers.

## BookControllerIT: one test per row of table 4.2

| Status | Situation | Test | $.status |
|---|---|---|---|
| 201 | Librarian adds a valid book | librarianCanAddAValidBook | SUCCESS |
| 400 | Blank title | addingABookWithABlankTitleIsABadRequest | BAD_REQUEST |
| 401 | No token at all | addingABookWithoutATokenIsUnauthorized | no envelope |
| 403 | A MEMBER tries to add a book | memberCannotAddABook | no envelope |
| 404 | GET /api/v1/books/9999 | gettingABookThatDoesNotExistIsNotFound | NOT_FOUND |

## LoanControllerIT

memberCanBorrowABook: a MEMBER borrows a book. LoanEventProducer is replaced by
@MockitoBean, so Kafka is not needed, and the test verifies that the event was published.

## Added to the application

- ApiResponse envelope and GlobalExceptionHandler (400, 404)
- SecurityConfig: LIBRARIAN to add, update or delete books; MEMBER to borrow
- AddBookRequest with validation; POST /api/v1/books now returns 201

Note: books and loans are still held in memory. The PostgreSQL container is started and
connected as the test datasource, but the application does not store data in it yet.

## Run

Start Docker Desktop, then:

    cd CiT-Java-Alvin
    .\gradlew.bat integrationTest

In a second terminal, run `docker ps` while the tests run.
