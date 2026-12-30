package com.joas.library_api.service;

import java.util.Set;

import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.joas.library_api.dto.BookRequest;
import com.joas.library_api.dto.BookResponse;
import com.joas.library_api.dto.PageResponse;
import com.joas.library_api.exception.BookCannotBeDeletedException;
import com.joas.library_api.exception.BookNotFoundException;
import com.joas.library_api.model.Book;
import com.joas.library_api.repository.BookRepository;
import com.joas.library_api.repository.BookSpecifications;
import com.joas.library_api.repository.LoanRepository;

@Service
public class BookService {
	

	private final BookRepository bookRepository;
	private final LoanRepository loanRepository;
	private static final Set<String> SORTABLE_FIELDS = Set.of("id", "title", "author", "category", "status");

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
    public PageResponse<BookResponse> findAll(String title, String author, String category,
            Boolean available, Pageable pageable) {
        Pageable safe = PageableSupport.sanitize(pageable, SORTABLE_FIELDS);
        Specification<Book> spec = BookSpecifications.filter(title, author, category, available);
        return PageResponse.from(bookRepository.findAll(spec, safe).map(BookResponse::from));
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