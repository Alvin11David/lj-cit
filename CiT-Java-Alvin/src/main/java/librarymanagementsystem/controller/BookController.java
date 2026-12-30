package librarymanagementsystem.controller;

import jakarta.validation.Valid;
import librarymanagementsystem.dto.AddBookRequest;
import librarymanagementsystem.dto.ApiResponse;
import librarymanagementsystem.dto.BookPageResponse;
import librarymanagementsystem.dto.BookResponse;
import librarymanagementsystem.facade.LibraryFacade;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/books")
public class BookController {

    private final LibraryFacade facade;

    public BookController(LibraryFacade facade) {
        this.facade = facade;
    }

    public record BookRequest(String title, String author, int availableCopies) {}

    @GetMapping("/{id}")
    public BookResponse getBook(@PathVariable Long id) {
        return facade.findById(id);
    }

    @GetMapping
    public BookPageResponse listBooks(@RequestParam(defaultValue = "1") int page,
                                      @RequestParam(defaultValue = "10") int size) {
        return facade.listBooks(page, size);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApiResponse<BookResponse> addBook(@Valid @RequestBody AddBookRequest request) {
        BookResponse book = new BookResponse(request.id(), request.title(), request.author(), request.availableCopies());
        return ApiResponse.success(facade.addBook(book));
    }

    @PutMapping("/{id}")
    public BookResponse updateBook(@PathVariable Long id, @RequestBody BookRequest request) {
        return facade.updateBook(id, request.title(), request.author(), request.availableCopies());
    }

    @DeleteMapping("/{id}")
    public void deleteBook(@PathVariable Long id) {
        facade.deleteBook(id);
    }
}
