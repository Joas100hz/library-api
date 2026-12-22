package com.joas.library_api.dto;

import com.joas.library_api.model.Customer;

public record CustomerResponse(Long id, String name, String email) {

    public static CustomerResponse from(Customer customer) {
        return new CustomerResponse(customer.getId(), customer.getName(), customer.getEmail());
    }
}