package com.joas.library_api.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import com.joas.library_api.model.Book;
import com.joas.library_api.model.Customer;
import com.joas.library_api.model.Loan;

import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
class LoanRepositoryTest {

    @Autowired
    private LoanRepository loanRepository;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldPersistActiveLoanWithLoanDate() {
        Book book = bookRepository.save(new Book("Dom Casmurro", "Machado de Assis", "Romance"));
        Customer customer = customerRepository.save(new Customer("Cliente Teste", "loan-test@email.com"));

        Loan saved = loanRepository.save(new Loan(book, customer));
        entityManager.flush();
        entityManager.clear();

        Loan found = loanRepository.findById(saved.getId()).orElseThrow();

        assertThat(found.getLoanDate()).isNotNull();
        assertThat(found.getReturnDate()).isNull();
        assertThat(found.isActive()).isTrue();
    }

    @Test
    void shouldRejectDeletingBookReferencedByLoan() {
        Book book = bookRepository.save(new Book("Dom Casmurro", "Machado de Assis", "Romance"));
        Customer customer = customerRepository.save(new Customer("Cliente Teste", "loan-test@email.com"));
        loanRepository.saveAndFlush(new Loan(book, customer));
        Long bookId = book.getId();
        entityManager.clear();

        assertThatThrownBy(() -> {
            bookRepository.deleteById(bookId);
            bookRepository.flush();
        }).isInstanceOf(DataIntegrityViolationException.class);
    }
  
}