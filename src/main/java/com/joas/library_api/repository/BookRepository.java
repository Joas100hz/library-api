package com.joas.library_api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.joas.library_api.model.Book;

public interface BookRepository extends JpaRepository<Book, Long> {
}