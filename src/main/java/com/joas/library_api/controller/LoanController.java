package com.joas.library_api.controller;

import java.net.URI;

import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.SortDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.joas.library_api.dto.LoanRequest;
import com.joas.library_api.dto.LoanResponse;
import com.joas.library_api.dto.PageResponse;
import com.joas.library_api.service.LoanService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/loans")
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @PostMapping
    public ResponseEntity<LoanResponse> lend(@Valid @RequestBody LoanRequest request) {
        LoanResponse created = loanService.lend(request);
        URI location = ServletUriComponentsBuilder.fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(created.id())
                .toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping("/{id}")
    public LoanResponse findById(@PathVariable Long id) {
        return loanService.findById(id);
    }

    @PostMapping("/{id}/return")
    public LoanResponse registerReturn(@PathVariable Long id) {
        return loanService.registerReturn(id);
    }
    
    @GetMapping
    public PageResponse<LoanResponse> findAll(
            @RequestParam(required = false) Long bookId,
            @RequestParam(required = false) Long customerId,
            @RequestParam(required = false) Boolean active,
            @SortDefault(sort = "loanDate", direction = Sort.Direction.DESC) Pageable pageable) {
        return loanService.findAll(bookId, customerId, active, pageable);
    }
    
}