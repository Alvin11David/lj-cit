package librarymanagementsystem.dto;

import java.io.Serializable;
import java.util.List;

public record BookPageResponse(List<BookResponse> items, int page, long totalItems) implements Serializable {
}
