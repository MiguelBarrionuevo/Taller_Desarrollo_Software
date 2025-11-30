package bo.edu.ucb.microservices.core.registration.ms_registration.services;

import bo.edu.ucb.microservices.core.registration.ms_registration.mapper.RegistrationMapper;
import bo.edu.ucb.microservices.core.registration.ms_registration.model.Registration;
import bo.edu.ucb.microservices.core.registration.ms_registration.repository.RegistrationRepository;
import bo.edu.ucb.microservices.dto.registration.RegistrationDto;
import bo.edu.ucb.microservices.util.exceptions.InvalidInputException;
import bo.edu.ucb.microservices.util.exceptions.NotFoundException;
import bo.edu.ucb.microservices.util.http.ServiceUtil;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.logging.Level;

@Service
public class RegistrationService {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistrationService.class);

    private final ServiceUtil serviceUtil;
    private final RegistrationRepository repository;
    private final RegistrationMapper mapper;

    @Autowired
    public RegistrationService(ServiceUtil serviceUtil,
                               RegistrationRepository repository,
                               RegistrationMapper mapper) {
        this.serviceUtil = serviceUtil;
        this.repository = repository;
        this.mapper = mapper;
    }

    /**
     * Obtiene todos los registros de forma reactiva.
     */
    public Flux<RegistrationDto> getAllRegistrations() {
        LOGGER.info("Obteniendo todos los registros");
        return repository.findAll()
                .map(entity -> {
                    RegistrationDto dto = mapper.entityToDto(entity);
                    dto.setServiceAddress(serviceUtil.getServiceAddress());
                    return dto;
                });
    }

    /**
     * Crea un registro (cliente o bibliotecario) de forma reactiva.
     * Retorna un Mono<RegistrationDto> que emitirá el registro creado.
     */
    public Mono<RegistrationDto> createRegistration(RegistrationDto registrationDto) {
        if (registrationDto.getRegistrationId() < 1) {
            throw new InvalidInputException("ID de registro inválido: " + registrationDto.getRegistrationId());
        }

        Registration entity = mapper.dtoToEntity(registrationDto);

        return repository.save(entity)
                .log(LOGGER.getName(), Level.FINE)
                .onErrorMap(DuplicateKeyException.class,
                        ex -> new InvalidInputException(
                                "Llave duplicada, Registration Id: " + registrationDto.getRegistrationId()))
                .map(mapper::entityToDto);
    }

    /**
     * Obtiene un registro por su ID de negocio (int) de forma reactiva.
     */
    public Mono<RegistrationDto> getRegistration(int registrationId) {
        if (registrationId < 1) {
            throw new InvalidInputException("ID de registro inválido: " + registrationId);
        }

        return repository.findByRegistrationId(registrationId)
                .switchIfEmpty(Mono.error(
                        new NotFoundException("No se encontró registro para registrationId: " + registrationId)))
                .log(LOGGER.getName(), Level.FINE)
                .map(mapper::entityToDto)
                .map(this::setServiceAddress);
    }

    /**
     * Actualiza un registro por su ID de negocio (int) de forma reactiva.
     */
    public Mono<RegistrationDto> updateRegistration(int registrationId, RegistrationDto registrationDto) {
        if (registrationId < 1) {
            throw new InvalidInputException("ID de registro inválido: " + registrationId);
        }

        return repository.findByRegistrationId(registrationId)
                .switchIfEmpty(Mono.error(
                        new NotFoundException("No se encontró registro para registrationId: " + registrationId)))
                .flatMap(entity -> {
                    mapper.updateEntityFromDto(registrationDto, entity);
                    return repository.save(entity);
                })
                .log(LOGGER.getName(), Level.FINE)
                .map(mapper::entityToDto);
    }

    /**
     * Elimina un registro por su ID de negocio (int) de forma reactiva.
     */
    public Mono<Void> deleteRegistration(int registrationId) {
        if (registrationId < 1) {
            throw new InvalidInputException("ID de registro inválido: " + registrationId);
        }

        LOGGER.debug("deleteRegistration: eliminando registro con ID de negocio: {}", registrationId);

        return repository.findByRegistrationId(registrationId)
                .log(LOGGER.getName(), Level.FINE)
                .flatMap(repository::delete);
    }

    /**
     * Helper para añadir la dirección del servicio al DTO.
     */
    private RegistrationDto setServiceAddress(RegistrationDto dto) {
        dto.setServiceAddress(serviceUtil.getServiceAddress());
        return dto;
    }

    /**
     * Obtiene un registro por su ID de MongoDB (String) de forma reactiva.
     */
    public Mono<RegistrationDto> getRegistrationByMongoId(String mongoId) {
        return repository.findById(mongoId)
                .switchIfEmpty(Mono.error(
                        new NotFoundException("No se encontró registro para el ID de BD: " + mongoId)))
                .map(mapper::entityToDto)
                .map(this::setServiceAddress);
    }

    /**
     * Actualiza un registro por su ID de MongoDB (String) de forma reactiva.
     */
    public Mono<RegistrationDto> updateRegistrationByMongoId(String mongoId, RegistrationDto registrationDto) {
        return repository.findById(mongoId)
                .switchIfEmpty(Mono.error(
                        new NotFoundException("No se encontró registro para el ID de BD: " + mongoId)))
                .flatMap(entity -> {
                    mapper.updateEntityFromDto(registrationDto, entity);
                    return repository.save(entity);
                })
                .map(mapper::entityToDto);
    }

    /**
     * Elimina un registro por su ID de MongoDB (String) de forma reactiva.
     */
    public Mono<Void> deleteRegistrationByMongoId(String mongoId) {
        LOGGER.debug("deleteRegistrationByMongoId: eliminando registro con ID de BD: {}", mongoId);
        return repository.deleteById(mongoId);
    }
}
