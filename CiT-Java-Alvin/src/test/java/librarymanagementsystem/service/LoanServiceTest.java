package librarymanagementsystem.service;

import librarymanagementsystem.domain.Book;
import librarymanagementsystem.domain.Loan;
import librarymanagementsystem.exception.NotFoundException;
import librarymanagementsystem.repository.BookRepository;
import librarymanagementsystem.repository.LoanRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private LoanService loanService;

    @Test
    void successfulBorrowSavesExactlyOneLoan() {
        when(bookRepository.findById(10L)).thenReturn(Optional.of(new Book(10L, "Clean Code", "Robert Martin", 2)));
        when(loanRepository.countActiveLoansByMemberId("m1")).thenReturn(0);
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Loan loan = loanService.borrow(1L, "m1", 10L);

        assertThat(loan.getMemberId()).isEqualTo("m1");
        assertThat(loan.getBookId()).isEqualTo(10L);
        verify(loanRepository, times(1)).save(any(Loan.class));
    }

    @Test
    void borrowingBookThatDoesNotExistThrowsNotFoundException() {
        when(bookRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> loanService.borrow(1L, "m1", 999L))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining("Book not found");

        verify(loanRepository, never()).save(any(Loan.class));
    }

    @Test
    void memberWhoAlreadyHoldsThreeActiveLoansIsRejected() {
        when(bookRepository.findById(10L)).thenReturn(Optional.of(new Book(10L, "Clean Code", "Robert Martin", 2)));
        when(loanRepository.countActiveLoansByMemberId("m1")).thenReturn(3);

        assertThatThrownBy(() -> loanService.borrow(1L, "m1", 10L))
                .isInstanceOf(IllegalStateException.class)
                .hasMessageContaining("3 active loans");

        verify(loanRepository, never()).save(any(Loan.class));
    }
}
