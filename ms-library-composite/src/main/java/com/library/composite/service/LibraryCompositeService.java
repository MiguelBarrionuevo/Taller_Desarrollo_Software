package com.library.composite.service;

import com.library.BookDto;
import com.library.LibraryCompositeDto;
import com.library.LoanDto;
import com.library.composite.integration.LibraryCompositeIntegration;
import http.ServiceUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

@Service
public class LibraryCompositeService {

    private static final Logger LOGGER = LoggerFactory.getLogger(LibraryCompositeService.class);

    private final LibraryCompositeIntegration integration;
    private final ServiceUtil serviceUtil;

    @Autowired
    public LibraryCompositeService(LibraryCompositeIntegration integration, ServiceUtil serviceUtil) {
        this.integration = integration;
        this.serviceUtil = serviceUtil;
    }

    public Mono<LibraryCompositeDto> getLibraryComposite(int bookId) {
        LOGGER.info("Obteniendo información compuesta para el libro ID: {}", bookId);

        return Mono.zip(
                values -> createLibraryComposite((BookDto) values[0], (List<LoanDto>) values[1]),
                integration.getBook(bookId),
                integration.getLoansByBookId(bookId).collectList()
        ).doOnError(ex -> LOGGER.warn("Error obteniendo información compuesta para libro {}: {}", bookId, ex.toString()));
    }

    public Mono<LibraryCompositeDto> getUserLibraryInfo(int userId) {
        LOGGER.info("Obteniendo información compuesta para el usuario ID: {}", userId);

        return integration.getLoansByUserId(userId).collectList()
                .map(loans -> {
                    LibraryCompositeDto dto = new LibraryCompositeDto();
                    dto.setLoans(loans);
                    dto.setServiceAddress(serviceUtil.getServiceAddress());
                    return dto;
                });
    }

    private LibraryCompositeDto createLibraryComposite(BookDto book, List<LoanDto> loans) {
        LibraryCompositeDto composite = new LibraryCompositeDto();
        composite.setBook(book);
        composite.setLoans(loans);
        composite.setServiceAddress(serviceUtil.getServiceAddress());

        LOGGER.debug("Información compuesta creada para libro ID: {}", book.getBookId());
        return composite;
    }
}
