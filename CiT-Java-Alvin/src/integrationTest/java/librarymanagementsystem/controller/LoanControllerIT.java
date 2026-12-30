package librarymanagementsystem.controller;

import librarymanagementsystem.app.LibraryApplication;
import librarymanagementsystem.messaging.LoanEventProducer;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.MediaType;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.time.Duration;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.jwt;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest(classes = LibraryApplication.class, properties = {
        "spring.cache.type=simple",
        "spring.kafka.admin.auto-create=false",
        "spring.kafka.listener.auto-startup=false"
})
@AutoConfigureMockMvc
@Testcontainers
class LoanControllerIT {

    @Container
    @ServiceConnection
    static PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:17")
            .withStartupTimeout(Duration.ofMinutes(3));

    @Autowired
    MockMvc mockMvc;

    @MockitoBean
    LoanEventProducer loanEventProducer;

    @Test
    void memberCanBorrowABook() throws Exception {
        mockMvc.perform(post("/api/v1/loans")
                        .with(jwt().authorities(new SimpleGrantedAuthority("ROLE_MEMBER")))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"loanId": 1, "memberId": "member-42", "bookId": 1, "dueDate": "2027-01-15"}
                                """))
                .andExpect(status().isOk());

        verify(loanEventProducer).loanCreated(any());
    }
}
