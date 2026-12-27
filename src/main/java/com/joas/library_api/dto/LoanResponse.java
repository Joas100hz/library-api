package com.joas.library_api.dto;

import java.time.Instant;

import com.joas.library_api.model.Loan;

public record LoanResponse(
        Long id,
        Long bookId,
        String bookTitle,
        Long customerId,
        String customerName,
        Instant loanDate,
        Instant returnDate) {

    public static LoanResponse from(Loan loan) {
        return new LoanResponse(
                loan.getId(),
                loan.getBook().getId(),
                loan.getBook().getTitle(),
                loan.getCustomer().getId(),
                loan.getCustomer().getName(),
                loan.getLoanDate(),
                loan.getReturnDate());
    }
}