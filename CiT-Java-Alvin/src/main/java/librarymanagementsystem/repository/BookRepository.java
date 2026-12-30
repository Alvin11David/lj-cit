package librarymanagementsystem.repository;

import librarymanagementsystem.domain.Book;
import java.util.Optional;

public interface BookRepository {
    Optional<Book> findById(Long id);
}
