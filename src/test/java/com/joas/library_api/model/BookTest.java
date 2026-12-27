package com.joas.library_api.model;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import org.junit.jupiter.api.Test;

import com.joas.library_api.exception.BookUnavailableException;

class BookTest {

    @Test
    void shouldBecomeRentedWhenAvailable() {
        Book book = new Book("Dom Casmurro", "Machado de Assis", "Romance");

        book.markAsRented();

        assertThat(book.getStatus()).isEqualTo(BookStatus.RENTED);
    }

    @Test
    void shouldRejectRentingAnUnavailableBook() {
        Book book = new Book("Dom Casmurro", "Machado de Assis", "Romance");
        book.markAsRented();

        assertThatThrownBy(book::markAsRented)
                .isInstanceOf(BookUnavailableException.class)
                .hasMessageContaining("Dom Casmurro");
    }

    @Test
    void shouldBecomeAvailableAgainAfterReturn() {
        Book book = new Book("Dom Casmurro", "Machado de Assis", "Romance");
        book.markAsRented();

        book.markAsAvailable();

        assertThat(book.isAvailable()).isTrue();
    }
}