package org.nexus.librarymanagementsystem.common.configuration;


import org.apache.kafka.clients.admin.NewTopic;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.kafka.config.TopicBuilder;

@Configuration
public class KafkaTopicConfig {
    public static final String LOAN_CREATED = "library.loan-created";
    public static final String BOOK_RETURNED = "library.book-returned";

    @Bean
    NewTopic loanCreatedTopic(){
        return TopicBuilder.name(LOAN_CREATED).partitions(3).replicas(1).build();
    }

    @Bean
    NewTopic bookReturnedTopic(){
        return TopicBuilder.name(BOOK_RETURNED).partitions(3).replicas(1).build();
    }
}

