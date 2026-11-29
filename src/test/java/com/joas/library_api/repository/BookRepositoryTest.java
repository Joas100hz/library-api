package com.joas.library_api.repository;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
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
}