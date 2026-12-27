package com.joas.library_api.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.joas.library_api.exception.LoanAlreadyReturnedException;

class LoanTest {

    private Loan newLoan() {
        return new Loan(new Book("Dom Casmurro", "Machado de Assis", "Romance"),
                new Customer("Ana Souza", "ana@email.com"));
    }

    @Test
    void shouldBeActiveWhenCreated() {
        Loan loan = newLoan();

        assertThat(loan.isActive()).isTrue();
        assertThat(loan.getReturnDate()).isNull();
    }

    @Test
    void shouldRegisterReturn() {
        Loan loan = newLoan();

        loan.registerReturn();

        assertThat(loan.isActive()).isFalse();
        assertThat(loan.getReturnDate()).isNotNull();
    }

    @Test
    void shouldRejectSecondReturn() {
        Loan loan = newLoan();
        loan.registerReturn();

        assertThatThrownBy(loan::registerReturn)
                .isInstanceOf(LoanAlreadyReturnedException.class);
    }
}