package librarymanagementsystem.mapper;

import librarymanagementsystem.domain.Book;
import librarymanagementsystem.dto.BookResponse;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class BookMapperTest {

    private final BookMapper mapper = new BookMapper();

    @Test
    void copiesEveryFieldOfBookIntoResponseRecord() {
        Book book = new Book(1L, "Clean Code", "Robert Martin", 3);

        BookResponse response = mapper.toResponse(book);

        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.title()).isEqualTo("Clean Code");
        assertThat(response.author()).isEqualTo("Robert Martin");
        assertThat(response.availableCopies()).isEqualTo(3);
    }
}
