package com.joas.library_api.exception;

public class EmailAlreadyInUseException extends RuntimeException {

    public EmailAlreadyInUseException(String email) {
        super("Já existe um cliente cadastrado com o e-mail: " + email);
    }
}