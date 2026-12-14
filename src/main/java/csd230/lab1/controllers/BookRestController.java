package csd230.lab1.controllers;

import csd230.lab1.entities.BookEntity;
import csd230.lab1.repositories.BookEntityRepository;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.*;

@Tag(name = "Book REST API", description = "JSON API for managing books")
@RestController
@RequestMapping("/api/rest/books")
public class BookRestController extends AbstractCatalogRestController<BookEntity, Long> {

    public BookRestController(BookEntityRepository repository) {
        super(repository, BookNotFoundException::new);
    }

    @PutMapping("/{id}")
    public BookEntity replaceBook(@RequestBody BookEntity newBook, @PathVariable Long id) {
        return updateExisting(id, book -> {
            book.setTitle(newBook.getTitle());
            book.setAuthor(newBook.getAuthor());
            book.setPrice(newBook.getPrice());
            book.setCopies(newBook.getCopies());
            book.setIsbn(newBook.getIsbn());
            return book;
        });
    }
}