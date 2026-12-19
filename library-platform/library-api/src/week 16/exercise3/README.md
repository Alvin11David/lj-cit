Windows PowerShell 5.1
Copyright (C) Microsoft Corporation. All rights reserved.

PS C:\Users\User> docker exec -it kafka /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server localhost:9092 --topic library.loan-created
>Loan 1 :Testing
>
>Loan 2: Clean Code
>Loan 3: Spring in Action
>Loan 4: Effective Jav
>Loan 5: Kafka Guide
>^C
What's next:
Try Docker Debug for seamless, persistent debugging tools in any container or image → docker debug kafka
Learn more at https://docs.docker.com/go/debug-cli/
PS C:\Users\User> docker exec -it kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic library.loan-created --from-beginning
The consumer rebalance protocol (KIP-848) is production-ready! Set group.protocol=consumer to try it out. See https://kafka.apache.org/documentation/#consumer_rebalance_protocol
Loan 1 :Testing

Loan 2: Clean Code
Loan 3: Spring in Action
Loan 4: Effective Jav
Loan 5: Kafka Guide

PS C:\Users\User> docker exec -it kafka /opt/kafka/bin/kafka-console-producer.sh --bootstrap-server localhost:9092 --topic library.loancreated
>Loan 1: Clean Code
[2026-12-10 01:11:38,261] WARN [Producer clientId=console-producer] The metadata response from the cluster reported a recoverable issue with correlation id 5 : {library.loancreated=UNKNOWN_TOPIC_OR_PARTITION} (org.apache.kafka.clients.NetworkClient)
[2026-12-10 01:11:38,349] WARN [Producer clientId=console-producer] The metadata response from the cluster reported a recoverable issue with correlation id 6 : {library.loancreated=UNKNOWN_TOPIC_OR_PARTITION} (org.apache.kafka.clients.NetworkClient)
>Loan 2: Designing Data-Intensive Applications
>Loan 3: Spring in Action
>Loan 4: Effective Java
>Loan 5: Kafka: The Definitive Guide
>^C
What's next:
Try Docker Debug for seamless, persistent debugging tools in any container or image → docker debug kafka
Learn more at https://docs.docker.com/go/debug-cli/
PS C:\Users\User> docker exec -it kafka /opt/kafka/bin/kafka-console-consumer.sh --bootstrap-server localhost:9092 --topic library.loan-created --from-beginning
The consumer rebalance protocol (KIP-848) is production-ready! Set group.protocol=consumer to try it out. See https://kafka.apache.org/documentation/#consumer_rebalance_protocol

Loan 1 :Testing

Loan 2: Clean Code
Loan 3: Spring in Action
Loan 4: Effective Jav
Loan 5: Kafka Guide