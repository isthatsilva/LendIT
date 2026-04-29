package com.lendit.p2.controller;

import com.lendit.p2.dto.BookDto;
import com.lendit.p2.dto.CreateBookRequest;
import com.lendit.p2.model.User;
import com.lendit.p2.service.AuthService;
import com.lendit.p2.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;
    private final AuthService authService;

    public BookController(BookService bookService, AuthService authService) {
        this.bookService = bookService;
        this.authService = authService;
    }

    @GetMapping
    public List<BookDto> list(@RequestParam(required=false) String query,
                              @RequestParam(required=false) String category,
                              @RequestParam(required=false) Boolean availableOnly) {
        return bookService.search(query, category, availableOnly);
    }

    @GetMapping("/{id}")
    public BookDto get(@PathVariable Long id) {
        return bookService.getById(id);
    }

    @PostMapping
    public ResponseEntity<BookDto> create(@Valid @RequestBody CreateBookRequest req,
                                          @RequestHeader("Authorization") String auth) {
        authService.requireRole(auth, User.Role.STAFF);
        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.create(req));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id,
                                       @RequestHeader("Authorization") String auth) {
        authService.requireRole(auth, User.Role.STAFF);
        bookService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
