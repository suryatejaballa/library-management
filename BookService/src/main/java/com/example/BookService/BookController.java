package com.example.BookService;

import java.util.List;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/books")
public class BookController {
    private final BookRepository repo;

    public BookController(BookRepository repo) {
        this.repo = repo;
    }

    @PostMapping
    public Book add(@RequestBody Book book) {
        return repo.save(book);
    }

    @GetMapping
    public List<Book> all() {
        return repo.findAll();
    }

    @GetMapping("/search")
    public List<Book> search(@RequestParam String title) {
        return repo.findByTitleContainingIgnoreCase(title);
    }
    @PutMapping("/{id}/hold")
    public Book hold(@PathVariable("id") Long id) {
        Book b = repo.findById(id).orElseThrow();
        if (b.getAvailableCopies() < 1) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.CONFLICT, "No copies available");
        }
        b.setAvailableCopies(b.getAvailableCopies() - 1);
        return repo.save(b);
    }

    @PutMapping("/{id}/release")
    public Book release(@PathVariable("id") Long id) {
        Book b = repo.findById(id).orElseThrow();
        b.setAvailableCopies(b.getAvailableCopies() + 1);
        return repo.save(b);
    }
    @PutMapping("/{id}")
    public Book update(@PathVariable("id") Long id, @RequestBody Book book) {
        Book b = repo.findById(id).orElseThrow();
        b.setTitle(book.getTitle());
        b.setAuthor(book.getAuthor());
        b.setCategory(book.getCategory());
        b.setTotalCopies(book.getTotalCopies());
        b.setAvailableCopies(book.getAvailableCopies());
        return repo.save(b);
    }

    @DeleteMapping("/{id}")
    public String delete(@PathVariable("id") Long id) {
        repo.deleteById(id);
        return "Deleted";
    }

    @GetMapping("/category/{name}")
    public List<Book> byCategory(@PathVariable("name") String name) {
        return repo.findByCategoryIgnoreCase(name);
    }

    @GetMapping("/categories")
    public List<String> categories() {
        return repo.findAll().stream().map(Book::getCategory).distinct().toList();
    }
}