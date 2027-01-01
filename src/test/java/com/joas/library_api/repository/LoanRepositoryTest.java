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
    void shouldKnowWhetherBookAndCustomerHaveLoans() {
        Book book = bookRepository.save(new Book("Livro Um", "Autor", "Teste"));
        Customer borrower = customerRepository.save(new Customer("Cliente A", "exists-a@email.com"));
        Customer other = customerRepository.save(new Customer("Cliente B", "exists-b@email.com"));
        loanRepository.saveAndFlush(new Loan(book, borrower));

        assertThat(loanRepository.existsByBookId(book.getId())).isTrue();
        assertThat(loanRepository.existsByCustomerId(borrower.getId())).isTrue();
        assertThat(loanRepository.existsByCustomerId(other.getId())).isFalse();
    }
    
    private Customer newUniqueCustomer() {
        return customerRepository.save(new Customer("Cliente 7C",
                "c7-" + UUID.randomUUID() + "@email.com"));
    }

    @Test
    void shouldPageCustomerLoansWithBookAndCustomerLoaded() {
        Customer customer = newUniqueCustomer();
        for (int i = 1; i <= 3; i++) {
            Book book = bookRepository.save(new Book("Livro 7C " + i, "Autor", "Teste"));
            loanRepository.save(new Loan(book, customer));
        }
        entityManager.flush();
        entityManager.clear();

        Page<Loan> page = loanRepository.findAll(
                LoanSpecifications.filter(null, customer.getId(), null),
                PageRequest.of(0, 2, Sort.by(Sort.Direction.DESC, "id")));

        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getTotalPages()).isEqualTo(2);
        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getContent().get(0).getId()).isGreaterThan(page.getContent().get(1).getId());
        assertThat(Hibernate.isInitialized(page.getContent().get(0).getBook())).isTrue();
        assertThat(Hibernate.isInitialized(page.getContent().get(0).getCustomer())).isTrue();
    }

    @Test
    void shouldFilterLoansByBook() {
        Book book = bookRepository.save(new Book("Livro 7C", "Autor", "Teste"));
        loanRepository.save(new Loan(book, newUniqueCustomer()));
        loanRepository.save(new Loan(book, newUniqueCustomer()));
        loanRepository.save(new Loan(bookRepository.save(new Book("Outro", "Autor", "Teste")), newUniqueCustomer()));
        entityManager.flush();
        entityManager.clear();

        Page<Loan> page = loanRepository.findAll(
                LoanSpecifications.filter(book.getId(), null, null), PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isEqualTo(2);
    }

    @Test
    void shouldFilterActiveAndReturnedLoans() {
        Customer customer = newUniqueCustomer();
        Loan returned = loanRepository.save(new Loan(
                bookRepository.save(new Book("Devolvido", "Autor", "Teste")), customer));
        loanRepository.save(new Loan(
                bookRepository.save(new Book("Ativo", "Autor", "Teste")), customer));
        returned.registerReturn();
        entityManager.flush();
        entityManager.clear();

        Page<Loan> active = loanRepository.findAll(
                LoanSpecifications.filter(null, customer.getId(), true), PageRequest.of(0, 10));
        Page<Loan> finished = loanRepository.findAll(
                LoanSpecifications.filter(null, customer.getId(), false), PageRequest.of(0, 10));
        Page<Loan> all = loanRepository.findAll(
                LoanSpecifications.filter(null, customer.getId(), null), PageRequest.of(0, 10));

        assertThat(active.getTotalElements()).isEqualTo(1);
        assertThat(active.getContent().get(0).isActive()).isTrue();
        assertThat(finished.getTotalElements()).isEqualTo(1);
        assertThat(all.getTotalElements()).isEqualTo(2);
    }

    @Test
    void shouldReturnEmptyPageForCustomerWithoutLoans() {
        Customer customer = newUniqueCustomer();
        entityManager.flush();

        Page<Loan> page = loanRepository.findAll(
                LoanSpecifications.filter(null, customer.getId(), null), PageRequest.of(0, 10));

        assertThat(page.getContent()).isEmpty();
        assertThat(page.getTotalElements()).isZero();
    }
    
}