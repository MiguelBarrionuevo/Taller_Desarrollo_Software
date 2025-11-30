package com.library.loan.controller;

import com.library.LoanDto;
import com.library.loan.service.LoanService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/v1/loans")
@Tag(name = "Loan", description = "REST API para gestión de préstamos")
public class LoanController {

    private static final Logger LOGGER = LoggerFactory.getLogger(LoanController.class);
    private final LoanService loanService;

    @Autowired
    public LoanController(LoanService loanService) {
        this.loanService = loanService;
    }

    @Operation(summary = "Crea un nuevo préstamo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Préstamo creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    @PostMapping(consumes = "application/json", produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ROLE_LOAN_WRITE')")
    public Mono<LoanDto> createLoan(@Valid @RequestBody LoanDto dto) {
        LOGGER.info("POST /v1/loan, creando préstamo con ID: {}", dto.getLoanId());
        return loanService.createLoan(dto);
    }

    @Operation(summary = "Obtiene un préstamo por su ID")
    @GetMapping(value = "/{loanId}", produces = "application/json")
    @PreAuthorize("hasAuthority('ROLE_LOAN_READ')")
    public Mono<LoanDto> getLoan(@PathVariable int loanId) {
        LOGGER.info("GET /v1/loan/{}", loanId);
        return loanService.getLoan(loanId);
    }

    @Operation(summary = "Obtiene todos los préstamos")
    @GetMapping(produces = "application/json")
    @PreAuthorize("hasAuthority('ROLE_LOAN_READ')")
    public Flux<LoanDto> getAllLoans() {
        LOGGER.info("GET /v1/loan - obteniendo todos los préstamos");
        return loanService.getAllLoans();
    }

    @Operation(summary = "Obtiene préstamos por ID de libro")
    @GetMapping(value = "/book/{bookId}", produces = "application/json")
    @PreAuthorize("hasAuthority('ROLE_LOAN_READ')")
    public Flux<LoanDto> getLoansByBookId(@PathVariable int bookId) {
        LOGGER.info("GET /v1/loan/book/{}", bookId);
        return loanService.getLoansByBookId(bookId);
    }

    @Operation(summary = "Obtiene préstamos por ID de usuario")
    @GetMapping(value = "/user/{userId}", produces = "application/json")
    @PreAuthorize("hasAuthority('ROLE_LOAN_READ')")
    public Flux<LoanDto> getLoansByUserId(@PathVariable int userId) {
        LOGGER.info("GET /v1/loan/user/{}", userId);
        return loanService.getLoansByUserId(userId);
    }

    @Operation(summary = "Actualiza un préstamo existente")
    @PutMapping(value = "/{loanId}", consumes = "application/json", produces = "application/json")
    @PreAuthorize("hasAuthority('ROLE_LOAN_WRITE')")
    public Mono<LoanDto> updateLoan(@PathVariable int loanId, @Valid @RequestBody LoanDto dto) {
        LOGGER.info("PUT /v1/loan/{}", loanId);
        return loanService.updateLoan(loanId, dto);
    }

    @Operation(summary = "Marca un préstamo como devuelto")
    @PutMapping(value = "/{loanId}/return", produces = "application/json")
    @PreAuthorize("hasAuthority('ROLE_LOAN_WRITE')")
    public Mono<LoanDto> returnLoan(@PathVariable int loanId) {
        LOGGER.info("PUT /v1/loan/{}/return", loanId);
        return loanService.returnLoan(loanId);
    }

    @Operation(summary = "Elimina un préstamo")
    @DeleteMapping(value = "/{loanId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('ROLE_LOAN_WRITE')")
    public Mono<Void> deleteLoan(@PathVariable int loanId) {
        LOGGER.info("DELETE /v1/loan/{}", loanId);
        return loanService.deleteLoan(loanId);
    }
}
