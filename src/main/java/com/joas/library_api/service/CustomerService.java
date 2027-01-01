package com.joas.library_api.service;

import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.joas.library_api.dto.CustomerRequest;
import com.joas.library_api.dto.CustomerResponse;
import com.joas.library_api.dto.PageResponse;
import com.joas.library_api.exception.CustomerCannotBeDeletedException;
import com.joas.library_api.exception.CustomerNotFoundException;
import com.joas.library_api.exception.EmailAlreadyInUseException;
import com.joas.library_api.model.Customer;
import com.joas.library_api.repository.CustomerRepository;
import com.joas.library_api.repository.CustomerSpecifications;
import com.joas.library_api.repository.LoanRepository;

@Service
public class CustomerService {
	
	private final CustomerRepository customerRepository;
	private final LoanRepository loanRepository;

	public CustomerService(CustomerRepository customerRepository, LoanRepository loanRepository) {
	    this.customerRepository = customerRepository;
	    this.loanRepository = loanRepository;
	}

    @Transactional
    public CustomerResponse create(CustomerRequest request) {
        String email = Customer.normalizeEmail(request.email());
        if (customerRepository.existsByEmail(email)) {
            throw new EmailAlreadyInUseException(email);
        }
        Customer customer = new Customer(request.name(), email);
        return CustomerResponse.from(customerRepository.save(customer));
    }

    private static final Set<String> SORTABLE_FIELDS = Set.of("id", "name", "email");

    @Transactional(readOnly = true)
    public PageResponse<CustomerResponse> findAll(String name, String email, Pageable pageable) {
        Pageable safe = PageableSupport.sanitize(pageable, SORTABLE_FIELDS);
        Specification<Customer> spec = CustomerSpecifications.filter(name, email);
        return PageResponse.from(customerRepository.findAll(spec, safe).map(CustomerResponse::from));
    }

    @Transactional(readOnly = true)
    public CustomerResponse findById(Long id) {
        return CustomerResponse.from(getCustomerOrThrow(id));
    }

    @Transactional
    public CustomerResponse update(Long id, CustomerRequest request) {
        Customer customer = getCustomerOrThrow(id);
        String email = Customer.normalizeEmail(request.email());
        if (customerRepository.existsByEmailAndIdNot(email, id)) {
            throw new EmailAlreadyInUseException(email);
        }
        customer.updateDetails(request.name(), email);
        return CustomerResponse.from(customer);
    }

    @Transactional
    public void delete(Long id) {
        Customer customer = getCustomerOrThrow(id);
        if (loanRepository.existsByCustomerId(id)) {
            throw new CustomerCannotBeDeletedException(id);
        }
        customerRepository.delete(customer);
    }
    
    private Customer getCustomerOrThrow(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new CustomerNotFoundException(id));
    }
}