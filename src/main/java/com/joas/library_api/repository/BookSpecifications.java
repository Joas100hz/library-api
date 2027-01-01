package com.joas.library_api.repository;

import org.springframework.data.jpa.domain.Specification;

import com.joas.library_api.model.Book;
import com.joas.library_api.model.BookStatus;

public final class BookSpecifications {

    private BookSpecifications() {
    }

    public static Specification<Book> filter(String title, String author, String category, Boolean available) {
        return SpecificationSupport.<Book>matchAll()
                .and(SpecificationSupport.containsIgnoreCase("title", title))
                .and(SpecificationSupport.containsIgnoreCase("author", author))
                .and(SpecificationSupport.containsIgnoreCase("category", category))
                .and(hasAvailability(available));
    }

    private static Specification<Book> hasAvailability(Boolean available) {
        if (available == null) {
            return SpecificationSupport.matchAll();
        }
        BookStatus status = available ? BookStatus.AVAILABLE : BookStatus.RENTED;
        return (root, query, cb) -> cb.equal(root.get("status"), status);
    }
}