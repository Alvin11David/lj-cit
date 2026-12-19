# Exercise 6: Cache Book Details

## 20. Add the two dependencies and the configuration, and annotate a config class with `@EnableCaching`

Dependencies added in `build.gradle.kts`:
```kotlin
implementation("org.springframework.boot:spring-boot-starter-cache")
implementation("org.springframework.boot:spring-boot-starter-data-redis")
```

Configuration added in `src/main/resources/application.properties`:
```properties
spring.data.redis.host=localhost
spring.data.redis.port=6379
spring.cache.type=redis
spring.cache.redis.time-to-live=600000
```

Config class annotated with `@EnableCaching` (`config/CacheConfig.java`):
```java
package librarymanagementsystem.config;

import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableCaching
public class CacheConfig {
}
```

## 21. Make `BookResponse` Serializable and add `@Cacheable` to the facade's `findById`

`dto/BookResponse.java`:
```java
package librarymanagementsystem.dto;

import java.io.Serializable;

public record BookResponse(Long id, String title, String author) implements Serializable {
}
```

Facade method (`facade/LibraryFacade.java`):
```java
@Cacheable(value = "books", key = "#id")
public BookResponse findById(Long id) {
    log.info("Cache miss - fetching book {} from database", id);
    return books.get(id);
}

@CacheEvict(value = "books", key = "#id")
public BookResponse updateBook(Long id, String title, String author) {
    BookResponse updated = new BookResponse(id, title, author);
    books.put(id, updated);
    return updated;
}
```

## 22. Call `GET /api/v1/books/1` three times; confirm "Cache miss" is logged only once

Requests:
```text
GET /api/v1/books/1 -> {"id":1,"title":"Clean Code","author":"Robert C. Martin"}
GET /api/v1/books/1 -> {"id":1,"title":"Clean Code","author":"Robert C. Martin"}
GET /api/v1/books/1 -> {"id":1,"title":"Clean Code","author":"Robert C. Martin"}
```

App log (only one cache miss):
```text
2026-12-12T13:41:26.374+03:00  INFO ... l.facade.LibraryFacade : Cache miss - fetching book 1 from database
```
(2nd and 3rd calls returned from Redis cache, no additional "Cache miss" log.)

## 23. In `redis-cli`, run `TTL books::1`, then update the book and check the key has gone

TTL check:
```text
$ docker exec redis redis-cli TTL "books::1"
587
```

Key value present in Redis (serialized `BookResponse`):
```text
$ docker exec redis redis-cli GET "books::1"
... BookResponse ... "Robert C. Martin" ... "Clean Code"
```

Update the book:
```text
PUT /api/v1/books/1  {"title":"Clean Code (2nd Edition)","author":"Robert C. Martin"}
-> {"id":1,"title":"Clean Code (2nd Edition)","author":"Robert C. Martin"}
```

Check key is gone, then fetch again:
```text
$ docker exec redis redis-cli EXISTS "books::1"
0

$ GET /api/v1/books/1
{"id":1,"title":"Clean Code (2nd Edition)","author":"Robert C. Martin"}
```

Log shows cache was evicted and refilled on next read:
```text
2026-12-12T13:41:26.374+03:00 INFO ... Cache miss - fetching book 1 from database
2026-12-12T13:41:47.455+03:00 INFO ... Cache miss - fetching book 1 from database  (after update + GET)
```
