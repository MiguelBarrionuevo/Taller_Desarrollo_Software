package com.library.book.service;

import com.library.BookDto;
import com.library.book.mapper.BookMapper;
import com.library.book.model.Book;
import com.library.book.repository.BookRepository;
import exceptions.InvalidInputException;
import exceptions.NotFoundException;
import http.ServiceUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

@Service
public class BookService {

    private static final Logger LOGGER = LoggerFactory.getLogger(BookService.class);
    private final BookRepository bookRepository;
    private final BookMapper bookMapper;
    private final ServiceUtil serviceUtil;

    @Autowired
    public BookService(BookRepository bookRepository, BookMapper bookMapper, ServiceUtil serviceUtil) {
        this.bookRepository = bookRepository;
        this.bookMapper = bookMapper;
        this.serviceUtil = serviceUtil;
    }

    public Mono<BookDto> createBook(BookDto dto) {
        if (dto.getBookId() < 1) {
            throw new InvalidInputException("ID de libro inválido: " + dto.getBookId());
        }

        Book book = bookMapper.dtoToEntity(dto);
        
        return bookRepository.save(book)
                .onErrorMap(DuplicateKeyException.class, 
                    ex -> new InvalidInputException("Ya existe un libro con ID: " + dto.getBookId()))
                .map(b -> {
                    BookDto result = bookMapper.entityToDto(b);
                    result.setServiceAddress(serviceUtil.getServiceAddress());
                    LOGGER.info("Libro creado con ID: {}", result.getBookId());
                    return result;
                });
    }

    public Mono<BookDto> getBook(int bookId) {
        if (bookId < 1) {
            throw new InvalidInputException("ID de libro inválido: " + bookId);
        }

        return bookRepository.findByBookId(bookId)
                .switchIfEmpty(Mono.error(new NotFoundException("No se encontró libro con ID: " + bookId)))
                .map(book -> {
                    BookDto dto = bookMapper.entityToDto(book);
                    dto.setServiceAddress(serviceUtil.getServiceAddress());
                    LOGGER.info("Libro obtenido con ID: {}", dto.getBookId());
                    return dto;
                });
    }

    public Flux<BookDto> getAllBooks() {
        return bookRepository.findAll()
                .map(book -> {
                    BookDto dto = bookMapper.entityToDto(book);
                    dto.setServiceAddress(serviceUtil.getServiceAddress());
                    return dto;
                });
    }

    public Mono<BookDto> updateBook(int bookId, BookDto dto) {
        if (bookId < 1) {
            throw new InvalidInputException("ID de libro inválido: " + bookId);
        }

        return bookRepository.findByBookId(bookId)
                .switchIfEmpty(Mono.error(new NotFoundException("No se encontró libro con ID: " + bookId)))
                .flatMap(existingBook -> {
                    existingBook.setTitle(dto.getTitle());
                    existingBook.setAuthor(dto.getAuthor());
                    existingBook.setIsbn(dto.getIsbn());
                    existingBook.setGenre(dto.getGenre());
                    existingBook.setStatus(dto.getStatus());
                    existingBook.setAvailableCopies(dto.getAvailableCopies());
                    
                    return bookRepository.save(existingBook);
                })
                .map(book -> {
                    BookDto result = bookMapper.entityToDto(book);
                    result.setServiceAddress(serviceUtil.getServiceAddress());
                    LOGGER.info("Libro actualizado con ID: {}", result.getBookId());
                    return result;
                });
    }

    public Mono<Void> deleteBook(int bookId) {
        if (bookId < 1) {
            throw new InvalidInputException("ID de libro inválido: " + bookId);
        }

        return bookRepository.findByBookId(bookId)
                .switchIfEmpty(Mono.error(new NotFoundException("No se encontró libro con ID: " + bookId)))
                .flatMap(book -> bookRepository.delete(book))
                .doOnSuccess(v -> LOGGER.info("Libro eliminado con ID: {}", bookId));
    }
}
