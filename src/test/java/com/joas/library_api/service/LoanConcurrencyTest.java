package com.joas.library_api.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.joas.library_api.dto.LoanRequest;
import com.joas.library_api.exception.BookUnavailableException;
import com.joas.library_api.model.Book;
import com.joas.library_api.model.Customer;
import com.joas.library_api.repository.BookRepository;
import com.joas.library_api.repository.CustomerRepository;
import com.joas.library_api.repository.LoanRepository;

@SpringBootTest
class LoanConcurrencyTest {

    @Autowired
    private LoanService loanService;

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private CustomerRepository customerRepository;

    @Autowired
    private LoanRepository loanRepository;

    @Test
    void onlyOneOfTwoSimultaneousLoansShouldSucceed() throws Exception {
        Book book = bookRepository.save(new Book("Livro Concorrente", "Autor Teste", "Teste"));
        Customer first = customerRepository.save(new Customer("Cliente Um", "concurrency-1@email.com"));
        Customer second = customerRepository.save(new Customer("Cliente Dois", "concurrency-2@email.com"));

        ExecutorService executor = Executors.newFixedThreadPool(2);
        CountDownLatch ready = new CountDownLatch(2);
        CountDownLatch start = new CountDownLatch(1);
        List<Long> loanIds = new ArrayList<>();

        try {
            List<Future<Long>> futures = new ArrayList<>();
            for (Customer customer : List.of(first, second)) {
                futures.add(executor.submit(() -> {
                    ready.countDown();
                    start.await();
                    try {
                        return loanService.lend(new LoanRequest(book.getId(), customer.getId())).id();
                    } catch (BookUnavailableException ex) {
                        return null;
                    }
                }));
            }
            ready.await();
            start.countDown();

            for (Future<Long> future : futures) {
                Long loanId = future.get();
                if (loanId != null) {
                    loanIds.add(loanId);
                }
            }

            assertThat(loanIds).hasSize(1);
        } finally {
            executor.shutdownNow();
            loanIds.forEach(loanRepository::deleteById);
            bookRepository.deleteById(book.getId());
            customerRepository.deleteById(first.getId());
            customerRepository.deleteById(second.getId());
        }
    }
}