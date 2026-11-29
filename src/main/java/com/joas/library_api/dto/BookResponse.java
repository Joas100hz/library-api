package com.joas.library_api.dto;

import com.joas.library_api.model.Book;
import com.joas.library_api.model.BookStatus;

public record BookResponse(
        Long id,
        String title,
        String author,
        String category,
        BookStatus status) {

    public static BookResponse from(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getCategory(),
                book.getStatus());
    }
}