package com.joas.library_api.exception;

public class BookCannotBeDeletedException extends RuntimeException {

    public BookCannotBeDeletedException(Long id) {
    	super("O livro de id " + id + " possui empréstimos registrados e não pode ser excluído");    }
}