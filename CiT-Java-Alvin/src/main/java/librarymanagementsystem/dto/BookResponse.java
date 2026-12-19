package librarymanagementsystem.dto;

import java.io.Serializable;

public record BookResponse(Long id, String title, String author, int availableCopies) implements Serializable {
}
