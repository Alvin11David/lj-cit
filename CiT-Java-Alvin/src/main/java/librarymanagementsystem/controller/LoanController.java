package librarymanagementsystem.controller;

import librarymanagementsystem.facade.LibraryFacade;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;

@RestController
@RequestMapping("/loans")
public class LoanController {

    private final LibraryFacade facade;

    public LoanController(LibraryFacade facade) {
        this.facade = facade;
    }

    public record LoanRequest(long loanId, String memberId, long bookId, LocalDate dueDate) {}

    @PostMapping
    public String borrowBook(@RequestBody LoanRequest request) {
        facade.borrowBook(
                request.loanId(),
                request.memberId(),
                request.bookId(),
                request.dueDate()
        );
        return "Loan event published for " + request.loanId();
    }
}
