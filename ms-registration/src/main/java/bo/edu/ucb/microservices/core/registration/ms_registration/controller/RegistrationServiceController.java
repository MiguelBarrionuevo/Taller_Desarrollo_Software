package bo.edu.ucb.microservices.core.registration.ms_registration.controller;

import bo.edu.ucb.microservices.core.registration.ms_registration.services.RegistrationService;
import bo.edu.ucb.microservices.dto.registration.RegistrationDto;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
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
import reactor.core.publisher.Mono;

@RestController
@RequestMapping("/v1/registration")
@Tag(name = "Registration", description = "REST API para registro de clientes y bibliotecarios")
public class RegistrationServiceController {

    private static final Logger LOGGER = LoggerFactory.getLogger(RegistrationServiceController.class);

    private final RegistrationService registrationService;

    @Autowired
    public RegistrationServiceController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    // --- ENDPOINTS QUE OPERAN CON EL ID DE NEGOCIO (int) ---

    @Operation(summary = "Obtiene todos los registros")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Lista de registros obtenida exitosamente")
    })
    @GetMapping(produces = "application/json")
    @PreAuthorize("hasAuthority('ROLE_REGISTRATION_READ')")
    public Mono<Iterable<RegistrationDto>> getAllRegistrations() {
        LOGGER.info("GET /registration - obteniendo todos los registros");
        return registrationService.getAllRegistrations()
                .collectList()
                .map(list -> (Iterable<RegistrationDto>) list);
    }

    @Operation(summary = "Crea un nuevo registro usando su ID de negocio")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Registro creado"),
            @ApiResponse(responseCode = "400", description = "Datos inválidos")
    })
    @PostMapping(consumes = "application/json", produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAuthority('ROLE_REGISTRATION_WRITE')")
    public Mono<RegistrationDto> createRegistration(@Valid @RequestBody RegistrationDto dto) {
        LOGGER.info("POST /registration, creando registro con ID de negocio: {}", dto.getRegistrationId());
        return registrationService.createRegistration(dto);
    }

    @Operation(summary = "Obtiene un registro por su ID de negocio (int)")
    @GetMapping(value = "/{registrationId}", produces = "application/json")
    @PreAuthorize("hasAuthority('ROLE_REGISTRATION_READ')")
    public Mono<RegistrationDto> getRegistrationByBusinessId(
            @Parameter(description = "ID de negocio del registro", required = true, example = "101")
            @PathVariable("registrationId") int registrationId) {
        LOGGER.info("GET /registration/{}", registrationId);
        return registrationService.getRegistration(registrationId);
    }

    @Operation(summary = "Actualiza un registro por su ID de negocio (int)")
    @PutMapping(value = "/{registrationId}", consumes = "application/json", produces = "application/json")
    @PreAuthorize("hasAuthority('ROLE_REGISTRATION_WRITE')")
    public Mono<RegistrationDto> updateRegistrationByBusinessId(
            @PathVariable int registrationId, @RequestBody RegistrationDto dto) {
        LOGGER.info("PUT /registration/{}, actualizando con: {}", registrationId, dto);
        return registrationService.updateRegistration(registrationId, dto);
    }

    @Operation(summary = "Elimina un registro por su ID de negocio (int)")
    @DeleteMapping(value = "/{registrationId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('ROLE_REGISTRATION_WRITE')")
    public Mono<Void> deleteRegistrationByBusinessId(@PathVariable("registrationId") int registrationId) {
        LOGGER.info("DELETE /registration/{}", registrationId);
        return registrationService.deleteRegistration(registrationId);
    }

    // --- ENDPOINTS QUE OPERAN CON EL ID DE LA BASE DE DATOS (String de MongoDB) ---

    @Operation(summary = "Obtiene un registro por su ID de base de datos (String)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Registro encontrado"),
            @ApiResponse(responseCode = "404", description = "Registro no encontrado")
    })
    @GetMapping(value = "/db/{mongoId}", produces = "application/json")
    @PreAuthorize("hasAuthority('ROLE_REGISTRATION_READ')")
    public Mono<RegistrationDto> getRegistrationByMongoId(
            @Parameter(description = "ID del registro generado por MongoDB", required = true, example = "6724b1a434c3a3795388a10d")
            @PathVariable("mongoId") String mongoId) {
        LOGGER.info("GET /registration/db/{}", mongoId);
        return registrationService.getRegistrationByMongoId(mongoId);
    }

    @Operation(summary = "Actualiza un registro por su ID de base de datos (String)")
    @PutMapping(value = "/db/{mongoId}", consumes = "application/json", produces = "application/json")
    @PreAuthorize("hasAuthority('ROLE_REGISTRATION_WRITE')")
    public Mono<RegistrationDto> updateRegistrationByMongoId(
            @PathVariable String mongoId, @RequestBody RegistrationDto dto) {
        LOGGER.info("PUT /registration/db/{}, actualizando con: {}", mongoId, dto);
        return registrationService.updateRegistrationByMongoId(mongoId, dto);
    }

    @Operation(summary = "Elimina un registro por su ID de base de datos (String)")
    @DeleteMapping(value = "/db/{mongoId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasAuthority('ROLE_REGISTRATION_WRITE')")
    public Mono<Void> deleteRegistrationByMongoId(@PathVariable("mongoId") String mongoId) {
        LOGGER.info("DELETE /registration/db/{}", mongoId);
        return registrationService.deleteRegistrationByMongoId(mongoId);
    }
}
