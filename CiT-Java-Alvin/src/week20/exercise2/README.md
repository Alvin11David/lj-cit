# Exercise 2: Test the Loan Rules

Unit tests for LoanService and BookMapper.

## What the tests cover

1. A successful borrow saves exactly one loan
   - Test: successfulBorrowSavesExactlyOneLoan
   - Checks the borrow works and verifies loanRepository.save(...) was called once.

2. Borrowing a book that does not exist throws your not-found exception
   - Test: borrowingBookThatDoesNotExistThrowsNotFoundException
   - Checks NotFoundException is thrown and save is never called.

3. A member who already holds three active loans is rejected (the Week 12 rule)
   - Test: memberWhoAlreadyHoldsThreeActiveLoansIsRejected
   - Checks IllegalStateException is thrown when active loans are already 3 and save is never called.

4. BookMapper copies every field of a Book into its response record
   - Test: copiesEveryFieldOfBookIntoResponseRecord
   - Checks id, title, author, and availableCopies are copied into BookResponse.

## Files

Main code:
- CiT-Java-Alvin/src/main/java/librarymanagementsystem/domain/Book.java
- CiT-Java-Alvin/src/main/java/librarymanagementsystem/domain/Loan.java
- CiT-Java-Alvin/src/main/java/librarymanagementsystem/repository/BookRepository.java
- CiT-Java-Alvin/src/main/java/librarymanagementsystem/repository/LoanRepository.java
- CiT-Java-Alvin/src/main/java/librarymanagementsystem/exception/NotFoundException.java
- CiT-Java-Alvin/src/main/java/librarymanagementsystem/service/LoanService.java
- CiT-Java-Alvin/src/main/java/librarymanagementsystem/mapper/BookMapper.java

Tests:
- CiT-Java-Alvin/src/test/java/librarymanagementsystem/service/LoanServiceTest.java
- CiT-Java-Alvin/src/test/java/librarymanagementsystem/mapper/BookMapperTest.java

Run:

    cd CiT-Java-Alvin
    .\gradlew.bat test
