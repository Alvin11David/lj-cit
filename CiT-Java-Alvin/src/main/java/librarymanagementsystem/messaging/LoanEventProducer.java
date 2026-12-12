package librarymanagementsystem.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class LoanEventProducer {

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public LoanEventProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void loanCreated(LoanCreatedEvent event) {
        String correlationId = UUID.randomUUID().toString();

        try {
            String jsonMessage = objectMapper.writeValueAsString(event);

            Message<String> message = MessageBuilder
                    .withPayload(jsonMessage)
                    .setHeader(KafkaHeaders.TOPIC, "library.loan-created")
                    .setHeader(KafkaHeaders.KEY, event.data().memberId())
                    .setHeader("X-Correlation-Id", correlationId)
                    .build();

            kafkaTemplate.send(message);
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize LOAN_CREATED event", e);
        }
    }
}