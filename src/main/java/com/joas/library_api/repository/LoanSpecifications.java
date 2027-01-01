package com.joas.library_api.repository;

import org.springframework.data.jpa.domain.Specification;

import com.joas.library_api.model.Loan;

public final class LoanSpecifications {

    private LoanSpecifications() {
    }

    public static Specification<Loan> filter(Long bookId, Long customerId, Boolean active) {
        return SpecificationSupport.<Loan>matchAll()
                .and(hasBook(bookId))
                .and(hasCustomer(customerId))
                .and(isActive(active));
    }

    private static Specification<Loan> hasBook(Long bookId) {
        if (bookId == null) {
            return SpecificationSupport.matchAll();
        }
        return (root, query, cb) -> cb.equal(root.get("book").get("id"), bookId);
    }

    private static Specification<Loan> hasCustomer(Long customerId) {
        if (customerId == null) {
            return SpecificationSupport.matchAll();
        }
        return (root, query, cb) -> cb.equal(root.get("customer").get("id"), customerId);
    }

    private static Specification<Loan> isActive(Boolean active) {
        if (active == null) {
            return SpecificationSupport.matchAll();
        }
        return (root, query, cb) -> active
                ? cb.isNull(root.get("returnDate"))
                : cb.isNotNull(root.get("returnDate"));
    }
}