package librarymanagementsystem.messaging;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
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
        try {
            JsonNode root = objectMapper.readTree(message);
            String eventId = root.path("event_id").asText();
            String eventType = root.path("event_type").asText();

            log.info("Received event_id={}, event_type={}, correlation_id={}", eventId, eventType, correlationId);
        } catch (Exception e) {
            log.warn("Received non-JSON message: {}", message);
        }
    }
}
