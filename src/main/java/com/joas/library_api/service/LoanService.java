package com.joas.library_api.service;

import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.joas.library_api.dto.LoanRequest;
import com.joas.library_api.dto.LoanResponse;
import com.joas.library_api.dto.PageResponse;
import com.joas.library_api.exception.BookNotFoundException;
import com.joas.library_api.exception.CustomerNotFoundException;
import com.joas.library_api.exception.LoanNotFoundException;
import com.joas.library_api.model.Book;
import com.joas.library_api.model.Customer;
import com.joas.library_api.model.Loan;
import com.joas.library_api.repository.BookRepository;
import com.joas.library_api.repository.CustomerRepository;
import com.joas.library_api.repository.LoanRepository;

@Service
public class LoanService {

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final CustomerRepository customerRepository;

    public LoanService(LoanRepository loanRepository, BookRepository bookRepository,
            CustomerRepository customerRepository) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.customerRepository = customerRepository;
    }

    @Transactional
    public LoanResponse lend(LoanRequest request) {
        Customer customer = customerRepository.findById(request.customerId())
                .orElseThrow(() -> new CustomerNotFoundException(request.customerId()));
        Book book = bookRepository.findByIdForUpdate(request.bookId())
                .orElseThrow(() -> new BookNotFoundException(request.bookId()));

        book.markAsRented();
        Loan loan = loanRepository.save(new Loan(book, customer));
        return LoanResponse.from(loan);
    }

    @Transactional
    public LoanResponse registerReturn(Long loanId) {
        Loan loan = loanRepository.findByIdForUpdate(loanId)
                .orElseThrow(() -> new LoanNotFoundException(loanId));

        loan.registerReturn();
        loan.getBook().markAsAvailable();
        return LoanResponse.from(loan);
    }
    
    @Transactional(readOnly = true)
    public LoanResponse findById(Long id) {
        Loan loan = loanRepository.findById(id)
                .orElseThrow(() -> new LoanNotFoundException(id));
        return LoanResponse.from(loan);
    }
    
    @Transactional(readOnly = true)
    public List<LoanResponse> findByCustomer(Long customerId) {
        if (!customerRepository.existsById(customerId)) {
            throw new CustomerNotFoundException(customerId);
        }
        return loanRepository.findByCustomerIdWithDetails(customerId).stream()
                .map(LoanResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<LoanResponse> findByBook(Long bookId) {
        if (!bookRepository.existsById(bookId)) {
            throw new BookNotFoundException(bookId);
        }
        return loanRepository.findByBookIdWithDetails(bookId).stream()
                .map(LoanResponse::from)
                .toList();
    }
    
    private static final Set<String> SORTABLE_FIELDS = Set.of("id", "loanDate", "returnDate");

    @Transactional(readOnly = true)
    public PageResponse<LoanResponse> findAll(Pageable pageable) {
        Pageable safe = PageableSupport.sanitize(pageable, SORTABLE_FIELDS);
        return PageResponse.from(loanRepository.findAllWithDetails(safe).map(LoanResponse::from));
    }
    
}