package com.joas.library_api.dto;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Set;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import jakarta.validation.ConstraintViolation;
import jakarta.validation.Validation;
import jakarta.validation.Validator;

class BookRequestTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void shouldAcceptValidRequest() {
        BookRequest request = new BookRequest("Dom Casmurro", "Machado de Assis", "Romance");

        Set<ConstraintViolation<BookRequest>> violations = validator.validate(request);

        assertThat(violations).isEmpty();
    }

    @Test
    void shouldRejectBlankTitle() {
        BookRequest request = new BookRequest("   ", "Machado de Assis", "Romance");

        Set<ConstraintViolation<BookRequest>> violations = validator.validate(request);

        assertThat(violations).hasSize(1);
        assertThat(violations.iterator().next().getMessage()).isEqualTo("O título é obrigatório");
    }

    @Test
    void shouldRejectTitleLongerThan150Characters() {
        BookRequest request = new BookRequest("a".repeat(151), "Machado de Assis", "Romance");

        Set<ConstraintViolation<BookRequest>> violations = validator.validate(request);

        assertThat(violations).hasSize(1);
    }
}