package com.library.loan.repository;

import com.library.loan.model.Loan;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

public interface LoanRepository extends ReactiveCrudRepository<Loan, String> {
    Mono<Loan> findByLoanId(int loanId);
    Flux<Loan> findByBookId(int bookId);
    Flux<Loan> findByUserId(int userId);
    Flux<Loan> findByStatus(String status);
}
