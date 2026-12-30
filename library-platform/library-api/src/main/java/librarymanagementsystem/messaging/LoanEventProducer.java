package librarymanagementsystem.messaging;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import librarymanagementsystem.config.CorrelationIdFilter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.slf4j.MDC;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.stereotype.Component;

import java.util.Objects;
import java.util.UUID;

@Component
public class LoanEventProducer {

    private static final Logger log = LoggerFactory.getLogger(LoanEventProducer.class);

    private final KafkaTemplate<String, String> kafkaTemplate;
    private final ObjectMapper objectMapper;

    public LoanEventProducer(KafkaTemplate<String, String> kafkaTemplate, ObjectMapper objectMapper) {
        this.kafkaTemplate = kafkaTemplate;
        this.objectMapper = objectMapper;
    }

    public void loanCreated(LoanCreatedEvent event) {
        // Set by CorrelationIdFilter; only calls made outside a web request need a new one.
        String correlationId = Objects.requireNonNullElseGet(
                MDC.get(CorrelationIdFilter.MDC_KEY), () -> UUID.randomUUID().toString());

        try {
            String jsonMessage = objectMapper.writeValueAsString(event);

            Message<String> message = MessageBuilder
                    .withPayload(jsonMessage)
                    .setHeader(KafkaHeaders.TOPIC, "library.loan-created")
                    .setHeader(KafkaHeaders.KEY, event.data().memberId())
                    .setHeader("X-Correlation-Id", correlationId)
                    .build();

            kafkaTemplate.send(message).whenComplete((result, error) -> {
                // This runs on the Kafka producer thread, which does not have the request's MDC.
                try (var ignored = MDC.putCloseable(CorrelationIdFilter.MDC_KEY, correlationId)) {
                    if (error == null) {
                        log.info("Loan event published: loan_id={} event_id={}",
                                event.data().loanId(), event.eventId());
                    } else {
                        log.error("Loan event not published: loan_id={} event_id={}",
                                event.data().loanId(), event.eventId(), error);
                    }
                }
            });
        } catch (JsonProcessingException e) {
            throw new RuntimeException("Failed to serialize LOAN_CREATED event", e);
        }
    }
}