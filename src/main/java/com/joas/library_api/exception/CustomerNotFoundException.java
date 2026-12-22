package com.joas.library_api.exception;

public class CustomerNotFoundException extends RuntimeException {

    public CustomerNotFoundException(Long id) {
        super("Cliente não encontrado: id " + id);
    }
}