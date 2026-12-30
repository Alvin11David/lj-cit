package librarymanagementsystem.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;

public record AddBookRequest(
        @NotNull Long id,
        @NotBlank String title,
        @NotBlank String author,
        @PositiveOrZero int availableCopies
) {
}
