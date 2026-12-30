package librarymanagementsystem.facade;

import librarymanagementsystem.dto.BookPageResponse;
import librarymanagementsystem.dto.BookResponse;
import librarymanagementsystem.exception.NotFoundException;
import librarymanagementsystem.messaging.LoanCreatedData;
import librarymanagementsystem.messaging.LoanCreatedEvent;
import librarymanagementsystem.messaging.LoanEventProducer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.Caching;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class LibraryFacade {

    private static final String EVENT_TYPE = "LOAN_CREATED";
    private static final Logger log = LoggerFactory.getLogger(LibraryFacade.class);

    private final LoanEventProducer producer;
    private final Map<Long, LoanCreatedData> loans = new ConcurrentHashMap<>();
    private final Map<Long, BookResponse> books = new ConcurrentHashMap<>();
    private final Map<Long, String> loanStatus = new ConcurrentHashMap<>();

    public LibraryFacade(LoanEventProducer producer) {
        this.producer = producer;
        books.put(1L, new BookResponse(1L, "Clean Code", "Robert C. Martin", 3));
        books.put(2L, new BookResponse(2L, "Effective Java", "Joshua Bloch", 2));
        books.put(3L, new BookResponse(3L, "Designing Data-Intensive Applications", "Martin Kleppmann", 4));
        books.put(4L, new BookResponse(4L, "Spring in Action", "Craig Walls", 1));
    }

    @Caching(evict = {
            @CacheEvict(value = "books", key = "#bookId"),
            @CacheEvict(value = "bookPages", allEntries = true)
    })
    public void borrowBook(long loanId, String memberId, long bookId, LocalDate dueDate) {
        LoanCreatedData data = new LoanCreatedData(loanId, memberId, bookId, dueDate);
        saveLoan(data);
        loanStatus.put(loanId, "ACTIVE");
        adjustAvailableCopies(bookId, -1);

        LoanCreatedEvent event = new LoanCreatedEvent(
                UUID.randomUUID(),
                EVENT_TYPE,
                Instant.now(),
                data
        );

        producer.loanCreated(event);
    }

    @Caching(evict = {
            @CacheEvict(value = "books", key = "#bookId"),
            @CacheEvict(value = "bookPages", allEntries = true)
    })
    public void returnBook(long loanId, long bookId) {
        loanStatus.put(loanId, "RETURNED");
        adjustAvailableCopies(bookId, 1);
    }

    public java.util.Collection<LoanCreatedData> findAllLoans() {
        return loans.values();
    }

    public LoanCreatedData findLoan(long loanId) {
        return loans.get(loanId);
    }

    public List<LoanCreatedData> findActiveLoans() {
        log.info("Fetching active loans (JOIN FETCH style single query)");
        return loans.values().stream()
                .filter(l -> "ACTIVE".equals(loanStatus.get(l.loanId())))
                .sorted(Comparator.comparing(LoanCreatedData::loanId).reversed())
                .toList();
    }

    public List<LoanCreatedData> findLoansByMember(String memberId) {
        log.info("Fetching loans for member {} (indexed lookup)", memberId);
        return loans.values().stream()
                .filter(l -> memberId.equals(l.memberId()))
                .sorted(Comparator.comparing(LoanCreatedData::loanId).reversed())
                .toList();
    }

    @Cacheable(value = "books", key = "#id")
    public BookResponse findById(Long id) {
        log.info("Cache miss - fetching book {} from database", id);
        BookResponse book = books.get(id);
        if (book == null) {
            throw new NotFoundException("Book not found: " + id);
        }
        return book;
    }

    @Cacheable(cacheNames = "bookPages", key = "#page + '-' + #size", condition = "#page == 1")
    public BookPageResponse listBooks(int page, int size) {
        log.info("Cache miss - fetching catalogue page {} from database", page);
        List<BookResponse> all = books.values().stream()
                .sorted(Comparator.comparing(BookResponse::id))
                .toList();
        int from = Math.max(0, (page - 1) * size);
        int to = Math.min(all.size(), from + size);
        List<BookResponse> items = from >= all.size() ? List.of() : all.subList(from, to);
        return new BookPageResponse(items, page, all.size());
    }

    @Caching(evict = {
            @CacheEvict(value = "books", key = "#id"),
            @CacheEvict(value = "bookPages", allEntries = true)
    })
    public BookResponse updateBook(Long id, String title, String author, int availableCopies) {
        BookResponse updated = new BookResponse(id, title, author, availableCopies);
        books.put(id, updated);
        return updated;
    }

    @Caching(evict = {
            @CacheEvict(value = "books", key = "#book.id()"),
            @CacheEvict(value = "bookPages", allEntries = true)
    })
    public BookResponse addBook(BookResponse book) {
        books.put(book.id(), book);
        return book;
    }

    @Caching(evict = {
            @CacheEvict(value = "books", key = "#id"),
            @CacheEvict(value = "bookPages", allEntries = true)
    })
    public void deleteBook(Long id) {
        books.remove(id);
    }

    private void saveLoan(LoanCreatedData data) {
        loans.put(data.loanId(), data);
    }

    private void adjustAvailableCopies(long bookId, int delta) {
        BookResponse existing = books.get(bookId);
        if (existing != null) {
            books.put(bookId, new BookResponse(existing.id(), existing.title(), existing.author(), existing.availableCopies() + delta));
        }
    }
}
