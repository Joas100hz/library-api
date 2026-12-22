package com.joas.library_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.joas.library_api.model.Customer;

public interface CustomerRepository extends JpaRepository<Customer, Long> {

    boolean existsByEmail(String email);
    
    boolean existsByEmailAndIdNot(String email, Long id);
}