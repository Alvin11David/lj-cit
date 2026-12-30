package librarymanagementsystem.controller;

import librarymanagementsystem.dto.BookResponse;
import librarymanagementsystem.facade.LibraryFacade;
import librarymanagementsystem.messaging.LoanCreatedData;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class LoanController {

    private final LibraryFacade facade;

    public LoanController(LibraryFacade facade) {
        this.facade = facade;
    }

    public record LoanRequest(long loanId, String memberId, long bookId, LocalDate dueDate) {}
    public record ReturnRequest(long loanId, long bookId) {}

    @PostMapping("/loans")
    public String borrowBook(@RequestBody LoanRequest request) {
        facade.borrowBook(request.loanId(), request.memberId(), request.bookId(), request.dueDate());
        return "Loan event published for " + request.loanId();
    }

    @PostMapping("/loans/return")
    public String returnBook(@RequestBody ReturnRequest request) {
        facade.returnBook(request.loanId(), request.bookId());
        return "Returned loan " + request.loanId();
    }

    @GetMapping("/loans")
    public List<LoanCreatedData> listLoans(@RequestParam(required = false) String status) {
        if ("ACTIVE".equalsIgnoreCase(status)) {
            return facade.findActiveLoans();
        }
        return List.copyOf(facade.findAllLoans());
    }

    @GetMapping("/loans/{loanId}")
    public org.springframework.http.ResponseEntity<LoanCreatedData> getLoan(@PathVariable long loanId) {
        LoanCreatedData loan = facade.findLoan(loanId);
        return loan == null ? org.springframework.http.ResponseEntity.notFound().build() : org.springframework.http.ResponseEntity.ok(loan);
    }

    @GetMapping("/members/{id}/loans")
    public List<LoanCreatedData> memberLoans(@PathVariable("id") String memberId) {
        return facade.findLoansByMember(memberId);
    }
}
