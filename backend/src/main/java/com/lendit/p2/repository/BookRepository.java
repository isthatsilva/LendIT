package com.lendit.p2.repository;

import com.lendit.p2.model.Book;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {
    List<Book> findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(String t, String a);
    List<Book> findByCategoryIgnoreCase(String category);
    List<Book> findByAvailabilityStatus(Book.AvailabilityStatus status);
}
