package com.library.book.repository;

import com.library.book.model.Book;
import org.springframework.data.repository.reactive.ReactiveCrudRepository;
import reactor.core.publisher.Mono;

public interface BookRepository extends ReactiveCrudRepository<Book, String> {
    Mono<Book> findByBookId(int bookId);
}
