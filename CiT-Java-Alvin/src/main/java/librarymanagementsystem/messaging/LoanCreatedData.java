package librarymanagementsystem.messaging;

import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.LocalDate;

public record LoanCreatedData(
        @JsonProperty("loan_id") Long loanId,
        @JsonProperty("member_id") String memberId,
        @JsonProperty("book_id") Long bookId,
        @JsonProperty("due_date") LocalDate dueDate
) {
}
