package com.joas.library_api.exception;

public class BookUnavailableException extends RuntimeException {

    public BookUnavailableException(String title) {
        super("O livro '" + title + "' não está disponível para empréstimo");
    }
}