package com.joas.library_api.model;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class CustomerTest {

    @Test
    void shouldNormalizeEmailOnCreation() {
        Customer customer = new Customer("Ana Souza", "  Ana.Souza@Email.COM ");

        assertThat(customer.getEmail()).isEqualTo("ana.souza@email.com");
    }

    @Test
    void shouldNormalizeEmailOnUpdate() {
        Customer customer = new Customer("Ana Souza", "ana@email.com");

        customer.updateDetails("Ana Lima", "  ANA.LIMA@email.com");

        assertThat(customer.getName()).isEqualTo("Ana Lima");
        assertThat(customer.getEmail()).isEqualTo("ana.lima@email.com");
    }
}