package org.nexus.librarymanagementsystem.loan.messaging;


import org.apache.kafka.clients.producer.ProducerRecord;
import org.nexus.librarymanagementsystem.common.configuration.KafkaTopicConfig;
import org.nexus.librarymanagementsystem.common.web.CorrelationIdFilter;
import org.nexus.librarymanagementsystem.loan.model.Loan;
import org.slf4j.MDC;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.UUID;

@Component
public class LoanEventProducer {
    private final KafkaTemplate<String, String> kafkaTemplate;

    public LoanEventProducer(KafkaTemplate<String, String> kafkaTemplate){
        this.kafkaTemplate = kafkaTemplate;
    }


    private void publish(String topic, String eventType, Loan loan){
        String memberId = String.valueOf(loan.getMember().getId());

        String payload =
                """
                {"event_id":"%s","event_type":"%s","occurred_at":"%s","data":{"loan_id":%d,"member_id":"%s","book_id":%d,"due_date":"%s"}}"""
                        .formatted(
                                UUID.randomUUID(),
                                eventType,
                                Instant.now(),
                                loan.getId(),
                                memberId,
                                loan.getBook().getId(),
                                loan.getDueDate());

        ProducerRecord<String ,String> record = new ProducerRecord<>(topic, memberId, payload);

        String correlationId = MDC.get(CorrelationIdFilter.MDC_KEY);
        if (correlationId != null) {
            record.headers().add(CorrelationIdFilter.HEADER, correlationId.getBytes(StandardCharsets.UTF_8));
        }

        kafkaTemplate.send(record);


    }
    public void loanCreated(Loan loan){
        publish(KafkaTopicConfig.LOAN_CREATED, "LOAN_CREATED",loan);

    }

    public void bookReturned(Loan loan){
        publish(KafkaTopicConfig.BOOK_RETURNED, "BOOK_RETURNED",loan);
    }
}
