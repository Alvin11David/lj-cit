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

    @GetMapping
    public java.util.Collection<librarymanagementsystem.messaging.LoanCreatedData> listLoans() {
        return facade.findAllLoans();
    }

    @GetMapping("/{loanId}")
    public org.springframework.http.ResponseEntity<librarymanagementsystem.messaging.LoanCreatedData> getLoan(@PathVariable long loanId) {
        var loan = facade.findLoan(loanId);
        return loan == null ? org.springframework.http.ResponseEntity.notFound().build() : org.springframework.http.ResponseEntity.ok(loan);
    }
}
