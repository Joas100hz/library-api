package com.joas.library_api.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.joas.library_api.model.Loan;

import jakarta.persistence.LockModeType;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select l from Loan l where l.id = :id")
    Optional<Loan> findByIdForUpdate(@Param("id") Long id);
    
    boolean existsByBookId(Long bookId);

    boolean existsByCustomerId(Long customerId);

    @Query("select l from Loan l join fetch l.book join fetch l.customer "
            + "where l.customer.id = :customerId order by l.loanDate desc, l.id desc")
    List<Loan> findByCustomerIdWithDetails(@Param("customerId") Long customerId);

    @Query("select l from Loan l join fetch l.book join fetch l.customer "
            + "where l.book.id = :bookId order by l.loanDate desc, l.id desc")
    List<Loan> findByBookIdWithDetails(@Param("bookId") Long bookId);
    
    @Query(value = "select l from Loan l join fetch l.book join fetch l.customer",
    	       countQuery = "select count(l) from Loan l")
    	Page<Loan> findAllWithDetails(Pageable pageable);
    
}