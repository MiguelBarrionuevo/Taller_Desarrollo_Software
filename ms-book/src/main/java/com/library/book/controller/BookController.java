package com.library.book.controller;

import com.library.BookDto;
import com.library.book.service.BookService;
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
@RequestMapping("/v1/books")
@Tag(name = "Book", description = "REST API para gestión de libros")
public class BookController {

    private static final Logger LOGGER = LoggerFactory.getLogger(BookController.class);
    private final BookService bookService;

    @Autowired
    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @Operation(summary = "Crea un nuevo libro")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Libro creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    @PostMapping(consumes = "application/json", produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ROLE_BOOK_WRITE')")
    public Mono<BookDto> createBook(@Valid @RequestBody BookDto dto) {
        LOGGER.info("POST /v1/books, creando libro con ID: {}", dto.getBookId());
        return bookService.createBook(dto);
    }

    @Operation(summary = "Obtiene un libro por su ID")
    @GetMapping(value = "/{bookId}", produces = "application/json")
    @PreAuthorize("hasAuthority('ROLE_BOOK_READ')")
    public Mono<BookDto> getBook(@PathVariable int bookId) {
        LOGGER.info("GET /v1/books/{}", bookId);
        return bookService.getBook(bookId);
    }

    @Operation(summary = "Obtiene todos los libros")
    @GetMapping(produces = "application/json")
    @PreAuthorize("hasAuthority('ROLE_BOOK_READ')")
    public Flux<BookDto> getAllBooks() {
        LOGGER.info("GET /v1/books - obteniendo todos los libros");
        return bookService.getAllBooks();
    }

    @Operation(summary = "Actualiza un libro existente")
    @PutMapping(value = "/{bookId}", consumes = "application/json", produces = "application/json")
    @PreAuthorize("hasAuthority('ROLE_BOOK_WRITE')")
    public Mono<BookDto> updateBook(@PathVariable int bookId, @Valid @RequestBody BookDto dto) {
        LOGGER.info("PUT /v1/book/{}", bookId);
        return bookService.updateBook(bookId, dto);
    }

    @Operation(summary = "Elimina un libro")
    @DeleteMapping(value = "/{bookId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('ROLE_BOOK_WRITE')")
    public Mono<Void> deleteBook(@PathVariable int bookId) {
        LOGGER.info("DELETE /v1/book/{}", bookId);
        return bookService.deleteBook(bookId);
    }
}

