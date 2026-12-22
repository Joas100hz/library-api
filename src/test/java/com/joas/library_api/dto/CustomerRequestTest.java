package com.joas.library_api.dto;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import jakarta.validation.Validation;
import jakarta.validation.Validator;

class CustomerRequestTest {

    private static Validator validator;

    @BeforeAll
    static void setUp() {
        validator = Validation.buildDefaultValidatorFactory().getValidator();
    }

    @Test
    void shouldAcceptValidRequest() {
        assertThat(validator.validate(new CustomerRequest("Ana Souza", "ana@email.com"))).isEmpty();
    }

    @Test
    void shouldRejectBlankNameAndInvalidEmail() {
        assertThat(validator.validate(new CustomerRequest("  ", "abc"))).hasSize(2);
    }
}