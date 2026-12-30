package com.hcl.books.controller;

import com.hcl.books.dto.BorrowRequest;
import com.hcl.books.dto.LoanResponse;
import com.hcl.books.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(value = "/api/v1/loans",
        produces = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
public class LoanController {

    private final LoanService loanService;

    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    // POST /api/v1/loans   body: { "memberId": 1, "bookId": 2 }      (the transactional "borrow")
    @PostMapping(consumes = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_XML_VALUE})
    @ResponseStatus(HttpStatus.CREATED)
    public LoanResponse borrow(@Valid @RequestBody BorrowRequest request) {
        return loanService.borrow(request);
    }

    // POST /api/v1/loans/5/return     (an action that changes state, so POST on a sub-path)
    @PostMapping("/{loanId}/return")
    public LoanResponse giveBack(@PathVariable Long loanId) {
        return loanService.returnLoan(loanId);
    }
}
