package com.joas.library_api.model;

import java.time.Instant;

import com.joas.library_api.exception.LoanAlreadyReturnedException;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "loans")
public class Loan {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(nullable = false)
    private Instant loanDate;

    private Instant returnDate;

    protected Loan() {
    }

    public Loan(Book book, Customer customer) {
        this.book = book;
        this.customer = customer;
        this.loanDate = Instant.now();
    }

    public boolean isActive() {
        return returnDate == null;
    }

    public void registerReturn() {
        if (!isActive()) {
            throw new LoanAlreadyReturnedException(id);
        }
        this.returnDate = Instant.now();
    }
    
    public Long getId() { return id; }
    public Book getBook() { return book; }
    public Customer getCustomer() { return customer; }
    public Instant getLoanDate() { return loanDate; }
    public Instant getReturnDate() { return returnDate; }
}