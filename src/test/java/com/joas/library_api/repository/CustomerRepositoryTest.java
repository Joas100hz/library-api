package com.joas.library_api.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import com.joas.library_api.model.Customer;

@SpringBootTest
@Transactional
class CustomerRepositoryTest {

    @Autowired
    private CustomerRepository customerRepository;

    @Test
    void shouldPersistCustomerAndGenerateId() {
        Customer saved = customerRepository.save(new Customer("Ana Souza", "ana@email.com"));

        assertThat(saved.getId()).isNotNull();
    }

    @Test
    void shouldFindOutWhetherEmailExists() {
        customerRepository.save(new Customer("Ana Souza", "ana@email.com"));

        assertThat(customerRepository.existsByEmail("ana@email.com")).isTrue();
        assertThat(customerRepository.existsByEmail("outro@email.com")).isFalse();
    }

    @Test
    void shouldRejectDuplicateEmailAtDatabaseLevel() {
        customerRepository.saveAndFlush(new Customer("Ana Souza", "ana@email.com"));

        assertThatThrownBy(() -> customerRepository.saveAndFlush(new Customer("Outra Ana", "ANA@email.com")))
                .isInstanceOf(DataIntegrityViolationException.class);
    }
    
    @Test
    void shouldIgnoreOwnIdWhenCheckingEmailForUpdate() {
        Customer saved = customerRepository.save(new Customer("Ana Souza", "ana@email.com"));

        assertThat(customerRepository.existsByEmailAndIdNot("ana@email.com", saved.getId())).isFalse();
        assertThat(customerRepository.existsByEmailAndIdNot("ana@email.com", 999999L)).isTrue();
    }
}