package com.joas.library_api.exception;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseEntity;

import jakarta.servlet.http.HttpServletRequest;

class GlobalExceptionHandlerTest {

    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();
    private final HttpServletRequest request = mock(HttpServletRequest.class);

    @Test
    void shouldReturn404WhenBookNotFound() {
        when(request.getRequestURI()).thenReturn("/books/99");

        ResponseEntity<ErrorResponse> response = handler.handleBookNotFound(new BookNotFoundException(99L), request);

        assertThat(response.getStatusCode().value()).isEqualTo(404);
        assertThat(response.getBody().message()).contains("99");
        assertThat(response.getBody().path()).isEqualTo("/books/99");
    }

    @Test
    void shouldReturn409WhenBookCannotBeDeleted() {
        ResponseEntity<ErrorResponse> response = handler
                .handleBookCannotBeDeleted(new BookCannotBeDeletedException(1L), request);

        assertThat(response.getStatusCode().value()).isEqualTo(409);
    }

    @Test
    void shouldHideDetailsOfUnexpectedErrors() {
        ResponseEntity<ErrorResponse> response = handler
                .handleUnexpected(new RuntimeException("senha do banco: 1234"), request);

        assertThat(response.getStatusCode().value()).isEqualTo(500);
        assertThat(response.getBody().message()).isEqualTo("Erro interno do servidor");
        assertThat(response.getBody().message()).doesNotContain("senha");
    }
    @Test
    void shouldReturn404WhenCustomerNotFound() {
        ResponseEntity<ErrorResponse> response = handler
                .handleCustomerNotFound(new CustomerNotFoundException(7L), request);

        assertThat(response.getStatusCode().value()).isEqualTo(404);
    }

    @Test
    void shouldReturn409WhenEmailAlreadyInUse() {
        ResponseEntity<ErrorResponse> response = handler
                .handleEmailAlreadyInUse(new EmailAlreadyInUseException("ana@email.com"), request);

        assertThat(response.getStatusCode().value()).isEqualTo(409);
    }
    
    @Test
    void shouldReturn409WhenBookUnavailable() {
        ResponseEntity<ErrorResponse> response = handler
                .handleBookUnavailable(new BookUnavailableException("Dom Casmurro"), request);

        assertThat(response.getStatusCode().value()).isEqualTo(409);
    }

    @Test
    void shouldReturn404WhenLoanNotFound() {
        ResponseEntity<ErrorResponse> response = handler
                .handleLoanNotFound(new LoanNotFoundException(7L), request);

        assertThat(response.getStatusCode().value()).isEqualTo(404);
    }

    @Test
    void shouldReturn409WhenLoanAlreadyReturned() {
        ResponseEntity<ErrorResponse> response = handler
                .handleLoanAlreadyReturned(new LoanAlreadyReturnedException(7L), request);

        assertThat(response.getStatusCode().value()).isEqualTo(409);
    }
    
    @Test
    void shouldReturn409WhenCustomerCannotBeDeleted() {
        ResponseEntity<ErrorResponse> response = handler
                .handleCustomerCannotBeDeleted(new CustomerCannotBeDeletedException(1L), request);

        assertThat(response.getStatusCode().value()).isEqualTo(409);
    }

    @Test
    void shouldReturn400WhenInvalidSortException() {
        ResponseEntity<ErrorResponse> response = handler
                .handleInvalidSort(new InvalidSortException("invalidField", Set.of("title", "author")), request);

        assertThat(response.getStatusCode().value()).isEqualTo(400);
    }
    
    
}