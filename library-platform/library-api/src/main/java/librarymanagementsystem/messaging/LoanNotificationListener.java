package librarymanagementsystem.messaging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import librarymanagementsystem.config.CorrelationIdFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.stereotype.Component;

@Component
public class LoanNotificationListener {

    private static final Logger log = LoggerFactory.getLogger(LoanNotificationListener.class);
    private final ObjectMapper objectMapper;

    public LoanNotificationListener(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "library.loan-created", groupId = "notification-service")
    public void onLoanCreated(
            String message,
            @Header(name = "X-Correlation-Id", required = false) String correlationId) {
        try (var ignored = MDC.putCloseable(CorrelationIdFilter.MDC_KEY, correlationId)) {
            JsonNode root = objectMapper.readTree(message);
            String eventId = root.path("event_id").asText();
            String eventType = root.path("event_type").asText();

            log.info("Received event_id={}, event_type={}", eventId, eventType);
        } catch (Exception e) {
            // The payload is not logged: it may hold personal data.
            log.warn("Received non-JSON message of length {}", message.length());
        }
    }
}
