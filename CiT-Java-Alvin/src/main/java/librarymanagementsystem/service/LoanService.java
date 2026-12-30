package librarymanagementsystem.service;

import librarymanagementsystem.domain.Loan;
import librarymanagementsystem.exception.NotFoundException;
import librarymanagementsystem.repository.BookRepository;
import librarymanagementsystem.repository.LoanRepository;

public class LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;

    public LoanService(LoanRepository loanRepository, BookRepository bookRepository) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
    }

    public Loan borrow(Long loanId, String memberId, Long bookId) {
        bookRepository.findById(bookId)
                .orElseThrow(() -> new NotFoundException("Book not found: " + bookId));

        int activeLoans = loanRepository.countActiveLoansByMemberId(memberId);
        if (activeLoans >= 3) {
            throw new IllegalStateException("Member already has 3 active loans");
        }

        Loan loan = new Loan(loanId, memberId, bookId, true);
        return loanRepository.save(loan);
    }
}
