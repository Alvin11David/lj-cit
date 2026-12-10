package librarymanagementsystem.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;
import java.util.UUID;

@Component
public class LoanEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public LoanEventProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void loanCreated(long loanId, String memberId, long bookId, LocalDate dueDate) {
        String eventId = UUID.randomUUID().toString();
        String correlationId = UUID.randomUUID().toString();
        String formattedDueDate = (dueDate != null) ? dueDate.toString() : LocalDate.now().plusDays(14).toString();

        Map<String, Object> payload = Map.of(
                "event_id", eventId,
                "event_type", "LOAN_CREATED",
                "occurred_at", Instant.now().toString(),
                "data", Map.of(
                        "loan_id", loanId,
                        "member_id", memberId,
                        "book_id", bookId,
                        "due_date", formattedDueDate
                )
        );

        try {
            String jsonMessage = objectMapper.writeValueAsString(payload);

            Message<String> message = MessageBuilder
                    .withPayload(jsonMessage)
                    .setHeader(KafkaHeaders.TOPIC, "library.loan-created")
                    .setHeader(KafkaHeaders.KEY, memberId)
                    .setHeader("X-Correlation-Id", correlationId)
                    .build();

            kafkaTemplate.send(message);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize LOAN_CREATED event", e);
        }
    }
}
