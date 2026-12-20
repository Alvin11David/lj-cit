package org.nexus.librarymanagementsystem.loan.messaging;


import org.nexus.librarymanagementsystem.loan.model.Loan;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

@Component
public class LoanEventProducer {
    private final KafkaTemplate<String, String> kafkaTemplate;

    public LoanEventProducer(KafkaTemplate<String, String> kafkaTemplate){
        this.kafkaTemplate = kafkaTemplate;
    }

    public void loanCreated(Loan loan){

    }
}
