package bo.edu.ucb.microservices.core.registration.ms_registration.config;

import bo.edu.ucb.microservices.core.registration.ms_registration.controller.RegistrationServiceController;
import bo.edu.ucb.microservices.dto.registration.RegistrationDto;
import bo.edu.ucb.microservices.util.events.Event;
import bo.edu.ucb.microservices.util.exceptions.EventProcessingException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import reactor.core.publisher.Flux;

import java.util.function.Function;

@Configuration
public class MessageProcessorConfig {

    private static final Logger LOGGER = LoggerFactory.getLogger(MessageProcessorConfig.class);

    private final RegistrationServiceController registrationServiceController;

    @Autowired
    public MessageProcessorConfig(RegistrationServiceController registrationServiceController) {
        this.registrationServiceController = registrationServiceController;
    }

    @Bean("messageProcessor")
    public Function<Flux<Event<Integer, RegistrationDto>>, Flux<Void>> messageProcessor() {
        return events -> events.flatMap(event -> {
            LOGGER.info("Procesando evento para la clave: {}", event.getKey());

            try {
                switch (event.getEventType()) {
                    case CREATE:
                        return registrationServiceController.createRegistration(event.getData())
                                .doOnNext(dto -> LOGGER.info("Registro creado con ID: {}", dto.getRegistrationId()))
                                .then(); // Mono<Void> -> Flux<Void> mediante flatMap

                    case DELETE:
                        return registrationServiceController.deleteRegistrationByBusinessId(event.getKey())
                                .doOnSuccess(v -> LOGGER.info("Registro eliminado con ID: {}", event.getKey()))
                                .then();

                    default:
                        String errorMessage = "Tipo de evento incorrecto: " + event.getEventType() + ", se espera CREATE o DELETE";
                        LOGGER.warn(errorMessage);
                        return Flux.error(new EventProcessingException(errorMessage));
                }
            } catch (Exception e) {
                LOGGER.error("Error procesando evento: {}", event.getKey(), e);
                return Flux.error(e);
            }
        });
    }
}
