package com.joas.library_api.exception;

import java.util.Set;
import java.util.TreeSet;

public class InvalidSortException extends RuntimeException {

    public InvalidSortException(String property, Set<String> allowed) {
        super("Campo de ordenação inválido: '" + property
                + "'. Campos permitidos: " + new TreeSet<>(allowed));
    }
}