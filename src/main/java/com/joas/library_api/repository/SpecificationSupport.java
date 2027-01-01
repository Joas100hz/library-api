package com.joas.library_api.repository;

import java.util.Locale;

import org.springframework.data.jpa.domain.Specification;

public final class SpecificationSupport {

    private static final char ESCAPE = '\\';

    private SpecificationSupport() {
    }

    public static <T> Specification<T> matchAll() {
        return (root, query, cb) -> cb.conjunction();
    }

    public static <T> Specification<T> containsIgnoreCase(String field, String value) {
        if (value == null || value.isBlank()) {
            return matchAll();
        }
        String pattern = "%" + escapeLike(value.trim().toLowerCase(Locale.ROOT)) + "%";
        return (root, query, cb) -> cb.like(cb.lower(root.<String>get(field)), pattern, ESCAPE);
    }

    private static String escapeLike(String value) {
        return value
                .replace("\\", "\\\\")
                .replace("%", "\\%")
                .replace("_", "\\_");
    }
}	