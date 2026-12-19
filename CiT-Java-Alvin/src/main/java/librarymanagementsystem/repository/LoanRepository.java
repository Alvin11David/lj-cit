package librarymanagementsystem.repository;

import librarymanagementsystem.domain.Loan;

public interface LoanRepository {
    Loan save(Loan loan);
    int countActiveLoansByMemberId(String memberId);
}
