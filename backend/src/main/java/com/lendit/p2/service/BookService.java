package com.lendit.p2.service;

import com.lendit.p2.dto.BookDto;
import com.lendit.p2.dto.CreateBookRequest;
import com.lendit.p2.model.Book;
import com.lendit.p2.repository.BookRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public List<BookDto> search(String query, String category, Boolean availableOnly) {
        List<Book> results;
        if (query != null && !query.isBlank()) {
            results = bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(query, query);
        } else if (category != null && !category.isBlank()) {
            results = bookRepository.findByCategoryIgnoreCase(category);
        } else if (Boolean.TRUE.equals(availableOnly)) {
            results = bookRepository.findByAvailabilityStatus(Book.AvailabilityStatus.AVAILABLE);
        } else {
            results = bookRepository.findAll();
        }
        return results.stream().map(BookDto::from).toList();
    }

    public BookDto getById(Long id) {
        return BookDto.from(findOrThrow(id));
    }

    public BookDto create(CreateBookRequest req) {
        Book b = new Book(req.title().trim(), req.author().trim(),
                req.isbn(), req.category(), req.description(),
                Book.AvailabilityStatus.AVAILABLE);
        return BookDto.from(bookRepository.save(b));
    }

    public void delete(Long id) {
        Book b = findOrThrow(id);
        if (b.getAvailabilityStatus() == Book.AvailabilityStatus.CHECKED_OUT) {
            throw new ResponseStatusException(HttpStatus.CONFLICT,
                    "Cannot delete a book that is currently checked out.");
        }
        bookRepository.delete(b);
    }

    public Book findOrThrow(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Book not found"));
    }
}
