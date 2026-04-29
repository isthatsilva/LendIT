package com.lendit.p2.controller;

import com.lendit.p2.dto.BorrowRequest;
import com.lendit.p2.dto.LoanDto;
import com.lendit.p2.service.AuthService;
import com.lendit.p2.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService loanService;
    private final AuthService authService;

    public LoanController(LoanService loanService, AuthService authService) {
        this.loanService = loanService;
        this.authService = authService;
    }

    @GetMapping("/me")
    public List<LoanDto> myLoans(@RequestHeader("Authorization") String auth) {
        return loanService.getUserLoans(authService.validateToken(auth));
    }

    @PostMapping
    public LoanDto borrow(@Valid @RequestBody BorrowRequest req,
                          @RequestHeader("Authorization") String auth) {
        return loanService.borrow(authService.validateToken(auth), req.bookId());
    }

    @PostMapping("/{loanId}/return")
    public LoanDto returnBook(@PathVariable Long loanId,
                              @RequestHeader("Authorization") String auth) {
        return loanService.returnBook(authService.validateToken(auth), loanId);
    }
}
