package com.joas.library_api.service;

import java.util.List;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.joas.library_api.dto.BookRequest;
import com.joas.library_api.dto.BookResponse;
import com.joas.library_api.exception.BookCannotBeDeletedException;
import com.joas.library_api.exception.BookNotFoundException;
import com.joas.library_api.model.Book;
import com.joas.library_api.repository.BookRepository;
import com.joas.library_api.repository.LoanRepository;

@Service
public class BookService {
	
	private final BookRepository bookRepository;
	private final LoanRepository loanRepository;

	public BookService(BookRepository bookRepository, LoanRepository loanRepository) {
	    this.bookRepository = bookRepository;
	    this.loanRepository = loanRepository;
	}

    @Transactional
    public BookResponse create(BookRequest request) {
        Book book = new Book(request.title(), request.author(), request.category());
        return BookResponse.from(bookRepository.save(book));
    }

    @Transactional(readOnly = true)
    public List<BookResponse> findAll() {
        return bookRepository.findAll().stream()
                .map(BookResponse::from)
                .toList();
    }

    @Transactional(readOnly = true)
    public BookResponse findById(Long id) {
        return BookResponse.from(getBookOrThrow(id));
    }

    @Transactional
    public BookResponse update(Long id, BookRequest request) {
        Book book = getBookOrThrow(id);
        book.updateDetails(request.title(), request.author(), request.category());
        return BookResponse.from(book);
    }

    @Transactional
    public void delete(Long id) {
        Book book = getBookOrThrow(id);
        if (loanRepository.existsByBookId(id)) {
            throw new BookCannotBeDeletedException(id);
        }
        bookRepository.delete(book);
    }

    private Book getBookOrThrow(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new BookNotFoundException(id));
    }
}