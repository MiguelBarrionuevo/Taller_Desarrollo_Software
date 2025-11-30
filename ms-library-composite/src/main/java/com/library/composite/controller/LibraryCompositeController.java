package com.library.composite.controller;

import com.library.BookDto;
import com.library.LibraryCompositeDto;
import com.library.LoanDto;
import com.library.composite.integration.LibraryCompositeIntegration;
import com.library.composite.service.LibraryCompositeService;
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
@RequestMapping("/v1/library")
@Tag(name = "Library Composite", description = "REST API compuesta para gestión de biblioteca")
public class LibraryCompositeController {

    private static final Logger LOGGER = LoggerFactory.getLogger(LibraryCompositeController.class);

    private final LibraryCompositeService compositeService;
    private final LibraryCompositeIntegration integration;

    @Autowired
    public LibraryCompositeController(
            LibraryCompositeService compositeService,
            LibraryCompositeIntegration integration
    ) {
        this.compositeService = compositeService;
        this.integration = integration;
    }

    // ========== ENDPOINTS COMPUESTOS ==========

    @Operation(summary = "Obtiene información completa de un libro con sus préstamos")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Información obtenida exitosamente"),
            @ApiResponse(responseCode = "404", description = "Libro no encontrado")
    })
    @GetMapping(value = "/book/{bookId}", produces = "application/json")
    @PreAuthorize("hasAnyAuthority('ROLE_BOOK_READ', 'ROLE_ADMIN')")
    public Mono<LibraryCompositeDto> getLibraryComposite(@PathVariable int bookId) {
        LOGGER.info("GET /v1/library/book/{}", bookId);
        return compositeService.getLibraryComposite(bookId);
    }

    @Operation(summary = "Obtiene información de préstamos de un usuario")
    @GetMapping(value = "/user/{userId}", produces = "application/json")
    @PreAuthorize("hasAnyAuthority('ROLE_LOAN_READ', 'ROLE_ADMIN')")
    public Mono<LibraryCompositeDto> getUserLibraryInfo(@PathVariable int userId) {
        LOGGER.info("GET /v1/library/user/{}", userId);
        return compositeService.getUserLibraryInfo(userId);
    }

    // ========== ENDPOINTS DELEGADOS A MS-BOOK ==========

    @Operation(summary = "Obtiene un libro por su ID")
    @GetMapping(value = "/books/{bookId}", produces = "application/json")
    @PreAuthorize("hasAnyAuthority('ROLE_BOOK_READ', 'ROLE_ADMIN')")
    public Mono<BookDto> getBook(@PathVariable int bookId) {
        LOGGER.info("GET /v1/library/books/{}", bookId);
        return integration.getBook(bookId);
    }

    @Operation(summary = "Obtiene todos los libros")
    @GetMapping(value = "/books", produces = "application/json")
    @PreAuthorize("hasAnyAuthority('ROLE_BOOK_READ', 'ROLE_ADMIN')")
    public Flux<BookDto> getAllBooks() {
        LOGGER.info("GET /v1/library/books");
        return integration.getAllBooks();
    }

    // ========== ENDPOINTS DELEGADOS A MS-LOAN ==========

    @Operation(summary = "Crea un nuevo préstamo")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Préstamo creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    @PostMapping(value = "/loans", consumes = "application/json", produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyAuthority('ROLE_LOAN_WRITE', 'ROLE_ADMIN')")
    public Mono<LoanDto> createLoan(@Valid @RequestBody LoanDto loanDto) {
        LOGGER.info("POST /v1/library/loans");
        return integration.createLoan(loanDto);
    }

    @Operation(summary = "Obtiene préstamos por ID de libro")
    @GetMapping(value = "/loans/book/{bookId}", produces = "application/json")
    @PreAuthorize("hasAnyAuthority('ROLE_LOAN_READ', 'ROLE_ADMIN')")
    public Flux<LoanDto> getLoansByBookId(@PathVariable int bookId) {
        LOGGER.info("GET /v1/library/loans/book/{}", bookId);
        return integration.getLoansByBookId(bookId);
    }

    @Operation(summary = "Obtiene préstamos por ID de usuario")
    @GetMapping(value = "/loans/user/{userId}", produces = "application/json")
    @PreAuthorize("hasAnyAuthority('ROLE_LOAN_READ', 'ROLE_ADMIN')")
    public Flux<LoanDto> getLoansByUserId(@PathVariable int userId) {
        LOGGER.info("GET /v1/library/loans/user/{}", userId);
        return integration.getLoansByUserId(userId);
    }
}
