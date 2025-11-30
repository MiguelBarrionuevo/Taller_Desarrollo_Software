package com.library.composite;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.security.oauth2.server.resource.web.reactive.function.client.ServerBearerExchangeFilterFunction;
import org.springframework.web.reactive.function.client.WebClient;

@SpringBootApplication
@ComponentScan(basePackages = {"com.library.composite", "http", "exceptions"})
public class MsLibraryCompositeApplication {

    private static final Logger LOGGER = LoggerFactory.getLogger(MsLibraryCompositeApplication.class);

    @Bean
    public WebClient.Builder webClientBuilder() {
        return WebClient.builder()
                .filter(new ServerBearerExchangeFilterFunction());
    }

    public static void main(String[] args) {
        SpringApplication.run(MsLibraryCompositeApplication.class, args);
        LOGGER.info("Microservicio compuesto de biblioteca iniciado");
    }
}
