package com.joas.library_api.exception;

public class CustomerCannotBeDeletedException extends RuntimeException {

    public CustomerCannotBeDeletedException(Long id) {
        super("O cliente de id " + id + " possui empréstimos registrados e não pode ser excluído");
    }
}