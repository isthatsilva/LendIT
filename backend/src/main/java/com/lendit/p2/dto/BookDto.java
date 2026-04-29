package com.lendit.p2.dto;

import com.lendit.p2.model.Book;

public record BookDto(Long id, String title, String author, String isbn,
                      String category, String description, String availabilityStatus) {
    public static BookDto from(Book b) {
        return new BookDto(b.getId(), b.getTitle(), b.getAuthor(), b.getIsbn(),
                b.getCategory(), b.getDescription(), b.getAvailabilityStatus().name());
    }
}
