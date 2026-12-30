package com.joas.library_api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.joas.library_api.dto.BookRequest;
import com.joas.library_api.dto.BookResponse;
import com.joas.library_api.exception.BookCannotBeDeletedException;
import com.joas.library_api.exception.BookNotFoundException;
import com.joas.library_api.model.Book;
import com.joas.library_api.model.BookStatus;
import com.joas.library_api.repository.BookRepository;
import com.joas.library_api.repository.LoanRepository;

@ExtendWith(MockitoExtension.class)
class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private BookService bookService;

    @Test
    void shouldCreateBookAsAvailable() {
        BookRequest request = new BookRequest("Dom Casmurro", "Machado de Assis", "Romance");
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> invocation.getArgument(0));

        BookResponse response = bookService.create(request);

        assertThat(response.title()).isEqualTo("Dom Casmurro");
        assertThat(response.status()).isEqualTo(BookStatus.AVAILABLE);
        verify(bookRepository).save(any(Book.class));
    }

    @Test
    void shouldThrowWhenBookNotFound() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> bookService.findById(99L))
                .isInstanceOf(BookNotFoundException.class);
    }

    @Test
    void shouldUpdateBookDetails() {
        Book book = new Book("Título antigo", "Autor antigo", "Categoria antiga");
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        BookResponse response = bookService.update(1L,
                new BookRequest("Título novo", "Autor novo", "Categoria nova"));

        assertThat(response.title()).isEqualTo("Título novo");
        assertThat(response.author()).isEqualTo("Autor novo");
        assertThat(response.status()).isEqualTo(BookStatus.AVAILABLE);
    }

    @Test
    void shouldDeleteAvailableBook() {
        Book book = new Book("Dom Casmurro", "Machado de Assis", "Romance");
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));

        bookService.delete(1L);

        verify(bookRepository).delete(book);
    }

    @Mock private LoanRepository loanRepository;
    @Test
    void shouldNotDeleteBookWithLoans() {
        Book book = new Book("Dom Casmurro", "Machado de Assis", "Romance");
        when(bookRepository.findById(1L)).thenReturn(Optional.of(book));
        when(loanRepository.existsByBookId(1L)).thenReturn(true);

        assertThatThrownBy(() -> bookService.delete(1L))
                .isInstanceOf(BookCannotBeDeletedException.class);

        verify(bookRepository, never()).delete(any());
    }
    
}