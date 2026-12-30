# Exercise 1: What Does Your Teammate Need?

> Goal: by the end of this week this list will shrink to **"Docker and one command"**.

## What a classmate must install/configure to run the Library API today

### Tools / software
- **Git** — to clone the repository.
- **JDK 17+** (Java) — required by Spring Boot 3.4.0 and the Gradle 9.3 wrapper (e.g., JDK 17 or 21).
- **Gradle** — no separate install needed; the project includes the Gradle wrapper (`gradlew` / `gradlew.bat`, Gradle 9.3.0).
- **Apache Kafka broker** — must be installed and running locally (Kafka-compatible broker; includes ZooKeeper or KRaft-mode setup depending on the Kafka distribution).

### Database
- **None required for runtime right now.** The Library API stores loans in memory (`ConcurrentHashMap`).
- Note: the PostgreSQL JDBC driver (`org.postgresql:postgresql:42.7.3`) is a dependency, but no datasource is configured/used by the Library API.

### Project / app settings (current)
- **Kafka bootstrap server:** `localhost:9092` (`spring.kafka.bootstrap-servers`)
- **Kafka topic:** `library.loan-created` (3 partitions, replication factor 1) — auto-created by the app on startup (`KafkaTopicConfig`), but the broker must be reachable.
- **Kafka consumer group:** `notification-service` (`spring.kafka.consumer.group-id`)
- **Kafka consumer offset reset:** `earliest`
- **Serializers/deserializers:** String key/value serializer & deserializer for producer/consumer.
- **HTTP port:** `8080` (Spring Boot default; port must be free).
- **Actuator endpoints exposed (local):** `health`, `metrics` (`application-local.properties`).
- **Spring Boot main class:** `librarymanagementsystem.app.LibraryApplication`.

### Secrets / credentials
- **None required today.** No API keys, database passwords, or external service credentials are configured.

### How to run (today)
1. Start a Kafka broker on `localhost:9092`.
2. From `CiT-Java-Alvin/`, run:
   - Windows: `.\gradlew.bat bootRun`
   - macOS/Linux: `./gradlew bootRun`
3. Call the API at `http://localhost:8080/loans`.
