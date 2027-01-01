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

import com.joas.library_api.dto.LoanRequest;
import com.joas.library_api.dto.LoanResponse;
import com.joas.library_api.dto.PageResponse;
import com.joas.library_api.exception.BookNotFoundException;
import com.joas.library_api.exception.BookUnavailableException;
import com.joas.library_api.exception.CustomerNotFoundException;
import com.joas.library_api.exception.InvalidSortException;
import com.joas.library_api.exception.LoanAlreadyReturnedException;
import com.joas.library_api.exception.LoanNotFoundException;
import com.joas.library_api.model.Book;
import com.joas.library_api.model.BookStatus;
import com.joas.library_api.model.Customer;
import com.joas.library_api.model.Loan;
import com.joas.library_api.repository.BookRepository;
import com.joas.library_api.repository.CustomerRepository;
import com.joas.library_api.repository.LoanRepository;

@ExtendWith(MockitoExtension.class)
class LoanServiceTest {

    @Mock
    private LoanRepository loanRepository;

    @Mock
    private BookRepository bookRepository;

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private LoanService loanService;

    private Book newBook() {
        return new Book("Dom Casmurro", "Machado de Assis", "Romance");
    }

    private Customer newCustomer() {
        return new Customer("Ana Souza", "ana@email.com");
    }

    @Test
    void shouldLendAvailableBook() {
        Book book = newBook();
        when(customerRepository.findById(1L)).thenReturn(Optional.of(newCustomer()));
        when(bookRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(book));
        when(loanRepository.save(any(Loan.class))).thenAnswer(invocation -> invocation.getArgument(0));

        LoanResponse response = loanService.lend(new LoanRequest(2L, 1L));

        assertThat(response.bookTitle()).isEqualTo("Dom Casmurro");
        assertThat(response.customerName()).isEqualTo("Ana Souza");
        assertThat(response.returnDate()).isNull();
        assertThat(book.getStatus()).isEqualTo(BookStatus.RENTED);
    }

    @Test
    void shouldNotLendUnavailableBook() {
        Book book = newBook();
        book.markAsRented();
        when(customerRepository.findById(1L)).thenReturn(Optional.of(newCustomer()));
        when(bookRepository.findByIdForUpdate(2L)).thenReturn(Optional.of(book));

        assertThatThrownBy(() -> loanService.lend(new LoanRequest(2L, 1L)))
                .isInstanceOf(BookUnavailableException.class);

        verify(loanRepository, never()).save(any());
    }

    @Test
    void shouldFailBeforeLockingWhenCustomerNotFound() {
        when(customerRepository.findById(1L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> loanService.lend(new LoanRequest(2L, 1L)))
                .isInstanceOf(CustomerNotFoundException.class);

        verify(bookRepository, never()).findByIdForUpdate(any());
    }

    @Test
    void shouldThrowWhenBookNotFoundOnLend() {
        when(customerRepository.findById(1L)).thenReturn(Optional.of(newCustomer()));
        when(bookRepository.findByIdForUpdate(2L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> loanService.lend(new LoanRequest(2L, 1L)))
                .isInstanceOf(BookNotFoundException.class);
    }

    @Test
    void shouldRegisterReturnAndMakeBookAvailable() {
        Book book = newBook();
        book.markAsRented();
        Loan loan = new Loan(book, newCustomer());
        when(loanRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(loan));

        LoanResponse response = loanService.registerReturn(1L);

        assertThat(response.returnDate()).isNotNull();
        assertThat(book.getStatus()).isEqualTo(BookStatus.AVAILABLE);
    }

    @Test
    void shouldRejectReturnOfAlreadyReturnedLoan() {
        Loan loan = new Loan(newBook(), newCustomer());
        loan.registerReturn();
        when(loanRepository.findByIdForUpdate(1L)).thenReturn(Optional.of(loan));

        assertThatThrownBy(() -> loanService.registerReturn(1L))
                .isInstanceOf(LoanAlreadyReturnedException.class);
    }

    @Test
    void shouldThrowWhenLoanNotFound() {
        when(loanRepository.findByIdForUpdate(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> loanService.registerReturn(99L))
                .isInstanceOf(LoanNotFoundException.class);
    }
    
    @Test
    void shouldFindLoanById() {
        when(loanRepository.findById(1L)).thenReturn(Optional.of(new Loan(newBook(), newCustomer())));

        LoanResponse response = loanService.findById(1L);

        assertThat(response.bookTitle()).isEqualTo("Dom Casmurro");
    }

    @Test
    void shouldThrowWhenLoanNotFoundOnFind() {
        when(loanRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> loanService.findById(99L))
                .isInstanceOf(LoanNotFoundException.class);
    }
    
    @Test
    void shouldListCustomerHistory() {
        when(customerRepository.existsById(1L)).thenReturn(true);
        when(loanRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(new Loan(newBook(), newCustomer())), PageRequest.of(0, 20), 1));

        PageResponse<LoanResponse> history = loanService.findByCustomer(1L, null, PageRequest.of(0, 20));

        assertThat(history.content()).hasSize(1);
        assertThat(history.content().get(0).bookTitle()).isEqualTo("Dom Casmurro");
    }

    @Test
    void shouldThrowWhenCustomerNotFoundOnHistory() {
        when(customerRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> loanService.findByCustomer(99L, null, PageRequest.of(0, 20)))
                .isInstanceOf(CustomerNotFoundException.class);

        verify(loanRepository, never()).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void shouldListBookHistory() {
        when(bookRepository.existsById(1L)).thenReturn(true);
        when(loanRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(new Loan(newBook(), newCustomer())), PageRequest.of(0, 20), 1));

        PageResponse<LoanResponse> history = loanService.findByBook(1L, null, PageRequest.of(0, 20));

        assertThat(history.content()).hasSize(1);
        assertThat(history.content().get(0).customerName()).isEqualTo("Ana Souza");
    }

    @Test
    void shouldThrowWhenBookNotFoundOnHistory() {
        when(bookRepository.existsById(99L)).thenReturn(false);

        assertThatThrownBy(() -> loanService.findByBook(99L, null, PageRequest.of(0, 20)))
                .isInstanceOf(BookNotFoundException.class);

        verify(loanRepository, never()).findAll(any(Specification.class), any(Pageable.class));
    }

    @Test
    void shouldReturnLoanPageWithIdTiebreaker() {
        when(loanRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(), PageRequest.of(0, 20), 0));

        PageResponse<LoanResponse> result = loanService.findAll(null, null, null, PageRequest.of(0, 20));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(loanRepository).findAll(any(Specification.class), captor.capture());
        assertThat(captor.getValue().getSort()).isEqualTo(Sort.by("id"));
        assertThat(result.content()).isEmpty();
    }

    @Test
    void shouldRejectInvalidLoanSortField() {
        Pageable invalid = PageRequest.of(0, 20, Sort.by("book.title"));

        assertThatThrownBy(() -> loanService.findAll(null, null, null, invalid))
                .isInstanceOf(InvalidSortException.class);

        verify(loanRepository, never()).findAll(any(Specification.class), any(Pageable.class));
    }
    
}