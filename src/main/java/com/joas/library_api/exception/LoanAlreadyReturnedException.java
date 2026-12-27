package com.joas.library_api.exception;

public class LoanAlreadyReturnedException extends RuntimeException {

    public LoanAlreadyReturnedException(Long id) {
        super("O empréstimo de id " + id + " já foi devolvido");
    }
}