package com.joas.library_api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;

import com.joas.library_api.dto.BookRequest;
import com.joas.library_api.dto.BookResponse;
import com.joas.library_api.dto.PageResponse;
import com.joas.library_api.exception.BookCannotBeDeletedException;
import com.joas.library_api.exception.BookNotFoundException;
import com.joas.library_api.exception.InvalidSortException;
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

        verify(bookRepository, never()).delete(any(Book.class));
    }
    
    @Test
    void shouldReturnPageWithIdTiebreaker() {
        Book book = new Book("Dom Casmurro", "Machado de Assis", "Romance");
        when(bookRepository.findAll(any(Specification.class), any(Pageable.class)))
                .thenReturn(new PageImpl<>(List.of(book), PageRequest.of(0, 20), 1));

        PageResponse<BookResponse> result =
                bookService.findAll(null, null, null, null, PageRequest.of(0, 20));

        ArgumentCaptor<Pageable> captor = ArgumentCaptor.forClass(Pageable.class);
        verify(bookRepository).findAll(any(Specification.class), captor.capture());
        assertThat(captor.getValue().getSort()).isEqualTo(Sort.by("id"));
        assertThat(result.content()).hasSize(1);
    }


    @Test
    void shouldRejectInvalidSortFieldWithoutQueryingRepository() {
        Pageable invalid = PageRequest.of(0, 20, Sort.by("foo"));

        assertThatThrownBy(() -> bookService.findAll(null, null, null, null, invalid))
                .isInstanceOf(InvalidSortException.class);

        verify(bookRepository, never()).findAll(any(Specification.class), any(Pageable.class));
    }
    
}