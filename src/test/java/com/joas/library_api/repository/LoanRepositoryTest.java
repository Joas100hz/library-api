package com.joas.library_api.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.List;
import java.util.UUID;

import org.hibernate.Hibernate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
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
    
    @Test
    void shouldLoadCustomerHistoryWithBookAndCustomerInOneQuery() {
        Customer customer = customerRepository.save(new Customer("Cliente Teste", "history-test@email.com"));
        Book first = bookRepository.save(new Book("Livro Um", "Autor", "Teste"));
        Book second = bookRepository.save(new Book("Livro Dois", "Autor", "Teste"));
        loanRepository.save(new Loan(first, customer));
        loanRepository.save(new Loan(second, customer));
        entityManager.flush();
        entityManager.clear();

        List<Loan> history = loanRepository.findByCustomerIdWithDetails(customer.getId());

        assertThat(history).hasSize(2);
        assertThat(history.get(0).getId()).isGreaterThan(history.get(1).getId());
        assertThat(Hibernate.isInitialized(history.get(0).getBook())).isTrue();
        assertThat(Hibernate.isInitialized(history.get(0).getCustomer())).isTrue();
    }

    @Test
    void shouldLoadBookHistoryWithCustomers() {
        Book book = bookRepository.save(new Book("Livro Um", "Autor", "Teste"));
        Customer a = customerRepository.save(new Customer("Cliente A", "history-a@email.com"));
        Customer b = customerRepository.save(new Customer("Cliente B", "history-b@email.com"));
        loanRepository.save(new Loan(book, a));
        loanRepository.save(new Loan(book, b));
        entityManager.flush();
        entityManager.clear();

        List<Loan> history = loanRepository.findByBookIdWithDetails(book.getId());

        assertThat(history).hasSize(2);
        assertThat(history).allMatch(loan -> Hibernate.isInitialized(loan.getCustomer()));
    }

    @Test
    void shouldKnowWhetherBookAndCustomerHaveLoans() {
        Book book = bookRepository.save(new Book("Livro Um", "Autor", "Teste"));
        Customer borrower = customerRepository.save(new Customer("Cliente A", "exists-a@email.com"));
        Customer other = customerRepository.save(new Customer("Cliente B", "exists-b@email.com"));
        loanRepository.saveAndFlush(new Loan(book, borrower));

        assertThat(loanRepository.existsByBookId(book.getId())).isTrue();
        assertThat(loanRepository.existsByCustomerId(borrower.getId())).isTrue();
        assertThat(loanRepository.existsByCustomerId(other.getId())).isFalse();
    }
    
    @Test
    void shouldPageLoansWithBookAndCustomerLoaded() {
        String suffix = UUID.randomUUID().toString();
        Customer customer = customerRepository.save(
                new Customer("Cliente Paginacao", "pag-" + suffix + "@email.com"));

        for (int i = 1; i <= 3; i++) {
            Book book = bookRepository.save(new Book("Livro paginacao " + i, "Autor", "Teste"));
            loanRepository.save(new Loan(book, customer));
        }

        entityManager.flush();
        entityManager.clear();

        Page<Loan> page = loanRepository.findAllWithDetails(PageRequest.of(0, 2, Sort.by("id")));

        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getTotalElements()).isGreaterThanOrEqualTo(3);
        assertThat(page.getContent().get(0).getId())
                .isLessThan(page.getContent().get(1).getId());
        assertThat(Hibernate.isInitialized(page.getContent().get(0).getBook())).isTrue();
        assertThat(Hibernate.isInitialized(page.getContent().get(0).getCustomer())).isTrue();
    }
}