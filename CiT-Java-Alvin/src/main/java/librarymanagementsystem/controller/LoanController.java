package librarymanagementsystem.controller;

import librarymanagementsystem.messaging.LoanEventProducer;
import org.springframework.web.bind.annotation.*;

import java.awt.print.Book;
import java.time.LocalDate;

@RestController
@RequestMapping("/loans")
public class LoanController {

    private final LoanEventProducer producer;

    public LoanController(LoanEventProducer producer) {
        this.producer = producer;
    }

    public record LoanRequest(long loanId, String memberId, long bookId, LocalDate dueDate) {}

    @PostMapping
    public String borrowBook(@RequestBody LoanRequest request) {
        producer.loanCreated(
                request.loanId(),
                request.memberId(),
                request.bookId(),
                request.dueDate()

        );
        return "Loan event published for " + request.loanId();
    }
}
