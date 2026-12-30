package librarymanagementsystem.domain;

public class Loan {
    private Long id;
    private String memberId;
    private Long bookId;
    private boolean active;

    public Loan(Long id, String memberId, Long bookId, boolean active) {
        this.id = id;
        this.memberId = memberId;
        this.bookId = bookId;
        this.active = active;
    }

    public Long getId() { return id; }
    public String getMemberId() { return memberId; }
    public Long getBookId() { return bookId; }
    public boolean isActive() { return active; }
}
