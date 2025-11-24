package bo.edu.ucb.microservices.core.registration.ms_registration.model;

import org.springframework.data.annotation.Id;
import org.springframework.data.annotation.Version;
import org.springframework.data.mongodb.core.index.CompoundIndex;
import org.springframework.data.mongodb.core.index.Indexed;
import org.springframework.data.mongodb.core.mapping.Document;

import java.util.Date;

// 1. @Document le dice a Spring que esta clase representa un documento en la colección "registrations" de MongoDB.
@Document(collection = "registrations")
// Índice compuesto para garantizar un documento único por (tipoDocumento + númeroDocumento).
@CompoundIndex(name = "doc_unique", def = "{'documentType': 1, 'documentNumber': 1}", unique = true)
public class Registration {

    // 2. @Id marca este campo como la clave primaria del documento. MongoDB lo generará automáticamente.
    @Id
    private String id;

    // 3. @Version se usa para "optimistic locking", evitando conflictos de actualización concurrente.
    @Version
    private Integer version;

    // 4. @Indexed(unique = true) crea un índice único en el campo de negocio 'registrationId'.
    @Indexed(unique = true)
    private int registrationId;

    // --- Campos principales del registro ---
    private String firstName;      // Nombres
    private String lastName;       // Apellidos
    private String role;           // CLIENT o LIBRARIAN

    private String documentType;   // CI, PASSPORT, OTHER
    private String documentNumber; // Número de documento (único junto con documentType)

    // Email único para evitar duplicados de cuenta
    @Indexed(unique = true)
    private String email;

    private String phone;          // Teléfono de contacto
    private String status;         // ACTIVE, INACTIVE, SUSPENDED

    private Date creationDate;     // Fecha de creación (alineado al patrón de Notification)

    // --- Constructores ---
    public Registration() {
    }

    public Registration(int registrationId,
                        String firstName,
                        String lastName,
                        String role,
                        String documentType,
                        String documentNumber,
                        String email,
                        String phone,
                        String status,
                        Date creationDate) {
        this.registrationId = registrationId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
        this.documentType = documentType;
        this.documentNumber = documentNumber;
        this.email = email;
        this.phone = phone;
        this.status = status;
        this.creationDate = creationDate;
    }

    // --- Getters y Setters ---

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public Integer getVersion() {
        return version;
    }

    public void setVersion(Integer version) {
        this.version = version;
    }

    public int getRegistrationId() {
        return registrationId;
    }

    public void setRegistrationId(int registrationId) {
        this.registrationId = registrationId;
    }

    public String getFirstName() {
        return firstName;
    }

    public void setFirstName(String firstName) {
        this.firstName = firstName;
    }

    public String getLastName() {
        return lastName;
    }

    public void setLastName(String lastName) {
        this.lastName = lastName;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public String getDocumentType() {
        return documentType;
    }

    public void setDocumentType(String documentType) {
        this.documentType = documentType;
    }

    public String getDocumentNumber() {
        return documentNumber;
    }

    public void setDocumentNumber(String documentNumber) {
        this.documentNumber = documentNumber;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public Date getCreationDate() {
        return creationDate;
    }

    public void setCreationDate(Date creationDate) {
        this.creationDate = creationDate;
    }
}
