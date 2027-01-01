package com.joas.library_api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import com.joas.library_api.dto.CustomerRequest;
import com.joas.library_api.dto.CustomerResponse;
import com.joas.library_api.dto.PageResponse;
import com.joas.library_api.exception.CustomerCannotBeDeletedException;
import com.joas.library_api.exception.CustomerNotFoundException;
import com.joas.library_api.exception.EmailAlreadyInUseException;
import com.joas.library_api.exception.InvalidSortException;
import com.joas.library_api.model.Customer;
import com.joas.library_api.repository.CustomerRepository;
import com.joas.library_api.repository.LoanRepository;

@ExtendWith(MockitoExtension.class)
class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    @Test
    void shouldCreateCustomerWithNormalizedEmail() {
        when(customerRepository.existsByEmail("ana@email.com")).thenReturn(false);
        when(customerRepository.save(any(Customer.class))).thenAnswer(invocation -> invocation.getArgument(0));

        CustomerResponse response = customerService.create(new CustomerRequest("Ana Souza", "  ANA@Email.com "));

        assertThat(response.email()).isEqualTo("ana@email.com");
        verify(customerRepository).save(any(Customer.class));
    }

    @Test
    void shouldRejectDuplicateEmailOnCreate() {
        when(customerRepository.existsByEmail("ana@email.com")).thenReturn(true);

        assertThatThrownBy(() -> customerService.create(new CustomerRequest("Ana Souza", "ANA@email.com")))
                .isInstanceOf(EmailAlreadyInUseException.class);

        verify(customerRepository, never()).save(any());
    }

    @Test
    void shouldThrowWhenCustomerNotFound() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.findById(99L))
                .isInstanceOf(CustomerNotFoundException.class);
    }

    @Test
    void shouldUpdateCustomerKeepingOwnEmail() {
        Customer customer = new Customer("Ana Souza", "ana@email.com");
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.existsByEmailAndIdNot("ana@email.com", 1L)).thenReturn(false);

        CustomerResponse response = customerService.update(1L, new CustomerRequest("Ana Lima", "ana@email.com"));

        assertThat(response.name()).isEqualTo("Ana Lima");
        assertThat(response.email()).isEqualTo("ana@email.com");
    }

    @Test
    void shouldRejectEmailBelongingToAnotherCustomerOnUpdate() {
        Customer customer = new Customer("Ana Souza", "ana@email.com");
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(customerRepository.existsByEmailAndIdNot("outra@email.com", 1L)).thenReturn(true);

        assertThatThrownBy(() -> customerService.update(1L, new CustomerRequest("Ana Souza", "outra@email.com")))
                .isInstanceOf(EmailAlreadyInUseException.class);

        assertThat(customer.getEmail()).isEqualTo("ana@email.com");
    }

    @Test
    void shouldDeleteExistingCustomer() {
        Customer customer = new Customer("Ana Souza", "ana@email.com");
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));

        customerService.delete(1L);

        verify(customerRepository).delete(customer);
    }

    @Test
    void shouldNotDeleteWhenCustomerNotFound() {
        when(customerRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> customerService.delete(99L))
                .isInstanceOf(CustomerNotFoundException.class);

        verify(customerRepository, never()).delete(any(Customer.class	));
    }
    
    @Mock private LoanRepository loanRepository;
    @Test
    void shouldNotDeleteCustomerWithLoans() {
        Customer customer = new Customer("Ana Souza", "ana@email.com");
        when(customerRepository.findById(1L)).thenReturn(Optional.of(customer));
        when(loanRepository.existsByCustomerId(1L)).thenReturn(true);

        assertThatThrownBy(() -> customerService.delete(1L))
                .isInstanceOf(CustomerCannotBeDeletedException.class);

        verify(customerRepository, never()).delete(any(Customer.class));
    }
    
    @Test
    void shouldReturnCustomerPageWithIdTiebreaker() {
        when(customerRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(new Customer("Ana Souza", "ana@email.com")),
                        PageRequest.of(0, 20), 1));

        PageResponse<CustomerResponse> result = customerService.findAll(null, null, PageRequest.of(0, 20));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(customerRepository).findAll(any(Specification.class), captor.capture());
        assertThat(captor.getValue().getSort()).isEqualTo(Sort.by("id"));
        assertThat(result.content()).hasSize(1);
    }

    @Test
    void shouldRejectInvalidCustomerSortField() {
        Pageable invalid = PageRequest.of(0, 20, Sort.by("password"));

        assertThatThrownBy(() -> customerService.findAll(null, null, invalid))
                .isInstanceOf(InvalidSortException.class);

        verify(customerRepository, never()).findAll(any(Specification.class), any(Pageable.class));
    }
    
}