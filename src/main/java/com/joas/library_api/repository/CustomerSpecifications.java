package com.joas.library_api.repository;

import org.springframework.data.jpa.domain.Specification;

import com.joas.library_api.model.Customer;

public final class CustomerSpecifications {

    private CustomerSpecifications() {
    }

    public static Specification<Customer> filter(String name, String email) {
        return SpecificationSupport.<Customer>matchAll()
                .and(SpecificationSupport.containsIgnoreCase("name", name))
                .and(SpecificationSupport.containsIgnoreCase("email", email));
    }
}