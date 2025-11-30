package com.library.composite.integration;

import com.library.BookDto;
import com.library.LoanDto;
import bo.edu.ucb.microservices.dto.notification.NotificationDto;
import bo.edu.ucb.microservices.dto.registration.RegistrationDto;
import com.fasterxml.jackson.databind.ObjectMapper;
import exceptions.InvalidInputException;
import exceptions.NotFoundException;
import http.HttpErrorInfo;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.io.IOException;

@Component
public class LibraryCompositeIntegration {

    private static final Logger LOGGER = LoggerFactory.getLogger(LibraryCompositeIntegration.class);

    private final WebClient webClient;
    private final ObjectMapper mapper;

    private final String bookServiceUrl;
    private final String loanServiceUrl;
    private final String registrationServiceUrl;
    private final String notificationServiceUrl;

    @Autowired
    public LibraryCompositeIntegration(
            WebClient.Builder webClientBuilder,
            ObjectMapper mapper,
            @Value("${app.book-service.host}") String bookServiceHost,
            @Value("${app.book-service.port}") int bookServicePort,
            @Value("${app.loan-service.host}") String loanServiceHost,
            @Value("${app.loan-service.port}") int loanServicePort,
            @Value("${app.registration-service.host}") String registrationServiceHost,
            @Value("${app.registration-service.port}") int registrationServicePort,
            @Value("${app.notification-service.host}") String notificationServiceHost,
            @Value("${app.notification-service.port}") int notificationServicePort
    ) {
        this.webClient = webClientBuilder.build();
        this.mapper = mapper;

        this.bookServiceUrl = "http://" + bookServiceHost + ":" + bookServicePort + "/v1/books";
        this.loanServiceUrl = "http://" + loanServiceHost + ":" + loanServicePort + "/v1/loans";
        this.registrationServiceUrl = "http://" + registrationServiceHost + ":" + registrationServicePort + "/v1/registration";
        this.notificationServiceUrl = "http://" + notificationServiceHost + ":" + notificationServicePort + "/v1/notification";

        LOGGER.info("Integración configurada:");
        LOGGER.info("  Book Service: {}", bookServiceUrl);
        LOGGER.info("  Loan Service: {}", loanServiceUrl);
        LOGGER.info("  Registration Service: {}", registrationServiceUrl);
        LOGGER.info("  Notification Service: {}", notificationServiceUrl);
    }

    // ========== BOOK SERVICE INTEGRATION ==========

    public Mono<BookDto> getBook(int bookId) {
        String url = bookServiceUrl + "/" + bookId;
        LOGGER.debug("Llamando a getBook en URL: {}", url);

        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(BookDto.class)
                .onErrorMap(WebClientResponseException.class, this::handleException);
    }

    public Flux<BookDto> getAllBooks() {
        String url = bookServiceUrl;
        LOGGER.debug("Llamando a getAllBooks en URL: {}", url);

        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToFlux(BookDto.class)
                .onErrorMap(WebClientResponseException.class, this::handleException);
    }

    // ========== LOAN SERVICE INTEGRATION ==========

    public Flux<LoanDto> getLoansByBookId(int bookId) {
        String url = loanServiceUrl + "/book/" + bookId;
        LOGGER.debug("Llamando a getLoansByBookId en URL: {}", url);

        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToFlux(LoanDto.class)
                .onErrorResume(error -> Flux.empty());
    }

    public Flux<LoanDto> getLoansByUserId(int userId) {
        String url = loanServiceUrl + "/user/" + userId;
        LOGGER.debug("Llamando a getLoansByUserId en URL: {}", url);

        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToFlux(LoanDto.class)
                .onErrorResume(error -> Flux.empty());
    }

    public Mono<LoanDto> createLoan(LoanDto loanDto) {
        String url = loanServiceUrl;
        LOGGER.debug("Llamando a createLoan en URL: {}", url);

        return webClient.post()
                .uri(url)
                .bodyValue(loanDto)
                .retrieve()
                .bodyToMono(LoanDto.class)
                .onErrorMap(WebClientResponseException.class, this::handleException);
    }

    // ========== REGISTRATION SERVICE INTEGRATION ==========

    public Mono<RegistrationDto> getRegistration(int registrationId) {
        String url = registrationServiceUrl + "/" + registrationId;
        LOGGER.debug("Llamando a getRegistration en URL: {}", url);

        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToMono(RegistrationDto.class)
                .onErrorResume(error -> Mono.empty());
    }

    // ========== NOTIFICATION SERVICE INTEGRATION ==========

    public Flux<NotificationDto> getNotificationsByUserId(int userId) {
        String url = notificationServiceUrl + "/user/" + userId;
        LOGGER.debug("Llamando a getNotificationsByUserId en URL: {}", url);

        return webClient.get()
                .uri(url)
                .retrieve()
                .bodyToFlux(NotificationDto.class)
                .onErrorResume(error -> Flux.empty());
    }

    // ========== ERROR HANDLING ==========

    private Throwable handleException(Throwable ex) {
        if (!(ex instanceof WebClientResponseException)) {
            LOGGER.warn("Error inesperado: {}", ex.toString());
            return ex;
        }

        WebClientResponseException wcre = (WebClientResponseException) ex;

        switch (HttpStatus.valueOf(wcre.getStatusCode().value())) {
            case NOT_FOUND:
                return new NotFoundException(getErrorMessage(wcre));
            case UNPROCESSABLE_ENTITY:
                return new InvalidInputException(getErrorMessage(wcre));
            default:
                LOGGER.warn("Error HTTP {}: {}", wcre.getStatusCode(), wcre.getStatusText());
                return ex;
        }
    }

    private String getErrorMessage(WebClientResponseException ex) {
        try {
            return mapper.readValue(ex.getResponseBodyAsString(), HttpErrorInfo.class).getMessage();
        } catch (IOException ioex) {
            return ex.getMessage();
        }
    }
}
