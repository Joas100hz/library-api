package com.joas.library_api.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import com.joas.library_api.exception.InvalidSortException;

class PageableSupportTest {

    private static final Set<String> ALLOWED = Set.of("id", "title", "author");

    @Test
    void shouldAddIdAsTiebreakerWhenUnsorted() {
        Pageable result = PageableSupport.sanitize(PageRequest.of(0, 10), ALLOWED);

        assertThat(result.getSort()).isEqualTo(Sort.by("id"));
    }

    @Test
    void shouldKeepClientSortAndAppendId() {
        Pageable input = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "title"));

        Pageable result = PageableSupport.sanitize(input, ALLOWED);

        assertThat(result.getSort()).isEqualTo(
                Sort.by(Sort.Order.desc("title"), Sort.Order.asc("id")));
    }

    @Test
    void shouldNotDuplicateIdWhenAlreadySortedById() {
        Pageable input = PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "id"));

        Pageable result = PageableSupport.sanitize(input, ALLOWED);

        assertThat(result.getSort()).isEqualTo(Sort.by(Sort.Direction.DESC, "id"));
    }

    @Test
    void shouldRejectPropertyOutsideWhitelist() {
        Pageable input = PageRequest.of(0, 10, Sort.by("password"));

        assertThatThrownBy(() -> PageableSupport.sanitize(input, ALLOWED))
                .isInstanceOf(InvalidSortException.class)
                .hasMessageContaining("password");
    }

    @Test
    void shouldPreservePageAndSize() {
        Pageable result = PageableSupport.sanitize(PageRequest.of(3, 15), ALLOWED);

        assertThat(result.getPageNumber()).isEqualTo(3);
        assertThat(result.getPageSize()).isEqualTo(15);
    }
}