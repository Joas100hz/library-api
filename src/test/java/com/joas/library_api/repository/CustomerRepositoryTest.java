package com.joas.library_api.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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
    
    @Test
    void shouldFilterCustomersByNameIgnoringCase() {
        String token = "zq7" + UUID.randomUUID().toString().substring(0, 8);
        customerRepository.save(new Customer("Ana " + token, token + "-a@email.com"));
        customerRepository.save(new Customer("Bia " + token, token + "-b@email.com"));
        customerRepository.save(new Customer("Carla", "carla-" + token + "@email.com"));

        Page<Customer> byName = customerRepository.findAll(
                CustomerSpecifications.filter(token.toUpperCase(), null), PageRequest.of(0, 10, Sort.by("name")));
        Page<Customer> byNameAndEmail = customerRepository.findAll(
                CustomerSpecifications.filter(token, "-b@"), PageRequest.of(0, 10));

        assertThat(byName.getTotalElements()).isEqualTo(2);
        assertThat(byNameAndEmail.getContent()).extracting(Customer::getName).containsExactly("Bia " + token);
    }
    
}