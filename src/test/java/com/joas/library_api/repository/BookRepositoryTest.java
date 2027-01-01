package com.joas.library_api.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import com.joas.library_api.model.Book;
import com.joas.library_api.model.BookStatus;

import jakarta.persistence.EntityManager;

@SpringBootTest
@Transactional
class BookRepositoryTest {

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private EntityManager entityManager;

    @Test
    void shouldPersistBookAndGenerateId() {
        Book book = new Book("Dom Casmurro", "Machado de Assis", "Romance");

        Book saved = bookRepository.save(book);

        assertThat(saved.getId()).isNotNull();
        assertThat(saved.getStatus()).isEqualTo(BookStatus.AVAILABLE);
    }

    @Test
    void shouldFindPersistedBookById() {
        Book saved = bookRepository.save(new Book("Dom Casmurro", "Machado de Assis", "Romance"));
        entityManager.flush();
        entityManager.clear();

        Optional<Book> found = bookRepository.findById(saved.getId());

        assertThat(found).isPresent();
        assertThat(found.get().getTitle()).isEqualTo("Dom Casmurro");
        assertThat(found.get().getAuthor()).isEqualTo("Machado de Assis");
    }
    
    private static final String TOKEN = "zq7token";

    @Test
    void shouldFilterByTitleIgnoringCaseAndPaginate() {
        bookRepository.save(new Book(TOKEN + " Alfa", "Autor A", "Teste"));
        bookRepository.save(new Book(TOKEN + " Beta", "Autor B", "Teste"));
        bookRepository.save(new Book(TOKEN + " Gama", "Autor C", "Teste"));

        Page<Book> page = bookRepository.findAll(
                BookSpecifications.filter("ZQ7TOKEN", null, null, null),
                PageRequest.of(0, 2, Sort.by("title")));

        assertThat(page.getTotalElements()).isEqualTo(3);
        assertThat(page.getContent()).hasSize(2);
        assertThat(page.getTotalPages()).isEqualTo(2);
    }

    @Test
    void shouldCombineAuthorAndAvailability() {
        bookRepository.save(new Book(TOKEN + " Livre", "Autora Xavier", "Teste"));
        Book rented = new Book(TOKEN + " Alugado", "Autora Xavier", "Teste");
        rented.markAsRented();
        bookRepository.save(rented);

        Page<Book> page = bookRepository.findAll(
                BookSpecifications.filter(TOKEN, "xavier", null, false),
                PageRequest.of(0, 10));

        assertThat(page.getContent()).extracting(Book::getTitle)
                .containsExactly(TOKEN + " Alugado");
    }

    @Test
    void shouldIgnoreBlankFilters() {
        bookRepository.save(new Book(TOKEN + " Qualquer", "Autor", "Teste"));

        Page<Book> page = bookRepository.findAll(
                BookSpecifications.filter("  ", "", null, null),
                PageRequest.of(0, 10));

        assertThat(page.getTotalElements()).isGreaterThanOrEqualTo(1);
    }

    @Test
    void shouldTreatPercentAsLiteralNotWildcard() {
        bookRepository.save(new Book(TOKEN + "100%", "Autor", "Teste"));
        bookRepository.save(new Book(TOKEN + "1000", "Autor", "Teste"));

        Page<Book> page = bookRepository.findAll(
                BookSpecifications.filter(TOKEN + "100%", null, null, null),
                PageRequest.of(0, 10));

        assertThat(page.getContent()).extracting(Book::getTitle)
                .containsExactly(TOKEN + "100%");
    }
}