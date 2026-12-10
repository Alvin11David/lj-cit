package librarymanagementsystem.controller;

import librarymanagementsystem.messaging.LoanEventProducer;
import org.springframework.web.bind.annotation.*;

import java.awt.print.Book;

@RestController
@RequestMapping("/loans")
public class LoanController {

    private final LoanEventProducer producer;

    public LoanController(LoanEventProducer producer) {
        this.producer = producer;
    }

    public record LoanRequest(String memberId, String bookTitle) {}

    @PostMapping
    public String borrowBook(@RequestBody LoanRequest request) {
        producer.loanCreated(request.memberId, request.bookTitle);
        return "Loan event published for " + request.bookTitle;
    }
}
