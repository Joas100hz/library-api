package com.joas.library_api.repository;

import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

import com.joas.library_api.model.Book;
import com.joas.library_api.model.BookStatus;

public final class BookSpecifications {

    private static final char ESCAPE = '\\';

    private BookSpecifications() {
    }

    public static Specification<Book> filter(String title, String author, String category, Boolean available) {
        Specification<Book> spec = (root, query, cb) -> cb.conjunction();
        return spec
                .and(containsIgnoreCase("title", title))
                .and(containsIgnoreCase("author", author))
                .and(containsIgnoreCase("category", category))
                .and(hasAvailability(available));
    }

    private static Specification<Book> containsIgnoreCase(String field, String value) {
        if (value == null || value.isBlank()) {
            return (root, query, cb) -> cb.conjunction();
        }
        String pattern = "%" + escapeLike(value.trim().toLowerCase(Locale.ROOT)) + "%";
        return (root, query, cb) -> cb.like(cb.lower(root.<String>get(field)), pattern, ESCAPE);
    }

    private static Specification<Book> hasAvailability(Boolean available) {
        if (available == null) {
            return (root, query, cb) -> cb.conjunction();
        }
        BookStatus status = available ? BookStatus.AVAILABLE : BookStatus.RENTED;
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }

    private static String escapeLike(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}