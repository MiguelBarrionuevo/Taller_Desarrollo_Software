package bo.edu.ucb.microservices.core.registration.ms_registration.repository;

import bo.edu.ucb.microservices.core.registration.ms_registration.model.Registration;
import org.springframework.data.mongodb.repository.Query;
import org.springframework.data.mongodb.repository.ReactiveMongoRepository; // CAMBIO: Import de la versión reactiva
import reactor.core.publisher.Flux; // CAMBIO: Import para múltiples resultados
import reactor.core.publisher.Mono; // CAMBIO: Import para un solo resultado (o ninguno)

// CAMBIO: Se extiende de ReactiveMongoRepository en lugar de MongoRepository
public interface RegistrationRepository extends ReactiveMongoRepository<Registration, String> {

    // --- 1. Derived Query (Consulta Derivada) ---
    // Spring Data "deriva" la consulta del nombre del método, pero ahora devuelve un 'Flux' o 'Mono'.

    /**
     * Busca todos los registros que coincidan con un rol (CLIENT o LIBRARIAN).
     * @param role El rol del usuario.
     * @return Un Flux que emitirá los registros encontrados.
     */
    Flux<Registration> findByRole(String role); // CAMBIO: List -> Flux

    /**
     * Busca todos los registros que coincidan con un estado (ACTIVE, INACTIVE, etc.).
     * @param status El estado del registro.
     * @return Un Flux que emitirá los registros encontrados.
     */
    Flux<Registration> findByStatus(String status); // CAMBIO: List -> Flux

    /**
     * Busca todos los registros que contengan una palabra en el nombre o apellido.
     * @param keyword Palabra clave a buscar (insensible a mayúsculas/minúsculas).
     * @return Un Flux que emitirá los registros coincidentes.
     */
    @Query("{ '$or': [ {'firstName': { $regex: ?0, $options: 'i' }}, {'lastName': { $regex: ?0, $options: 'i' }} ] }")
    Flux<Registration> findByNameContaining(String keyword); // CAMBIO: List -> Flux

    // --- MÉTODOS POR ID DE NEGOCIO ---

    /**
     * Busca un registro por su ID de negocio (campo registrationId).
     * @param registrationId El ID de negocio.
     * @return Un Mono que emitirá el registro si se encuentra.
     */
    Mono<Registration> findByRegistrationId(int registrationId); // CAMBIO: Optional -> Mono

    /**
     * Elimina un registro por su ID de negocio.
     * @param registrationId El ID de negocio a eliminar.
     * @return Un Mono<Void> que señala la finalización de la operación de borrado.
     */
    Mono<Void> deleteByRegistrationId(int registrationId); // CAMBIO: void -> Mono<Void>
}
