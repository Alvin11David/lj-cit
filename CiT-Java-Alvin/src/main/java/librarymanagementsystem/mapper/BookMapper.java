package librarymanagementsystem.mapper;

import librarymanagementsystem.domain.Book;
import librarymanagementsystem.dto.BookResponse;

public class BookMapper {

    public BookResponse toResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getAvailableCopies()
        );
    }
}
