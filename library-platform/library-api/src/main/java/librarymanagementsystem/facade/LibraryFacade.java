package librarymanagementsystem.facade;

import librarymanagementsystem.messaging.LoanCreatedData;
import librarymanagementsystem.messaging.LoanCreatedEvent;
import librarymanagementsystem.messaging.LoanEventProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LibraryFacade {

    private static final String EVENT_TYPE = "LOAN_CREATED";

    private static final Logger log = LoggerFactory.getLogger(LibraryFacade.class);

    private final LoanEventProducer producer;
    private final Map<Long, LoanCreatedData> loans = new ConcurrentHashMap<>();

    public LibraryFacade(LoanEventProducer producer) {
        this.producer = producer;
    }

    public void borrowBook(long loanId, String memberId, long bookId, LocalDate dueDate) {
        LoanCreatedData data = new LoanCreatedData(loanId, memberId, bookId, dueDate);
        saveLoan(data);
        // member_id is left out on purpose: the client chooses it, so it could be a phone number.
        log.info("Loan saved: loan_id={} book_id={} due_date={}", loanId, bookId, dueDate);

        LoanCreatedEvent event = new LoanCreatedEvent(
                UUID.randomUUID(),
                EVENT_TYPE,
                Instant.now(),
                data
        );

        producer.loanCreated(event);
    }

    public java.util.Collection<LoanCreatedData> findAllLoans() {
        return loans.values();
    }

    public LoanCreatedData findLoan(long loanId) {
        return loans.get(loanId);
    }

    private void saveLoan(LoanCreatedData data) {
        loans.put(data.loanId(), data);
    }
}
