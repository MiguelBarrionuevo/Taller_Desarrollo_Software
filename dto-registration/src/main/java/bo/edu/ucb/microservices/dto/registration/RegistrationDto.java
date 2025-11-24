package bo.edu.ucb.microservices.dto.registration;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

import java.time.OffsetDateTime;

@Schema(description = "DTO que representa el registro de una persona (cliente o bibliotecario)")
public class RegistrationDto {

    @Schema(description = "ID único del registro", example = "1")
    private int registrationId;

    @NotBlank(message = "El nombre es obligatorio")
    @Size(min = 2, max = 60, message = "El nombre debe tener entre 2 y 60 caracteres")
    @Schema(description = "Nombre(s) de la persona", example = "María Fernanda")
    private String firstName;

    @NotBlank(message = "El apellido es obligatorio")
    @Size(min = 2, max = 60, message = "El apellido debe tener entre 2 y 60 caracteres")
    @Schema(description = "Apellido(s) de la persona", example = "Rojas Núñez")
    private String lastName;

    @NotNull(message = "El rol es obligatorio")
    @Schema(description = "Rol dentro del sistema", example = "CLIENT")
    private Role role; // CLIENT o LIBRARIAN

    @NotNull(message = "El tipo de documento es obligatorio")
    @Schema(description = "Tipo de documento de identidad", example = "CI")
    private DocumentType documentType; // CI, PASSPORT, OTRO

    @NotBlank(message = "El número de documento es obligatorio")
    @Size(min = 4, max = 30, message = "El número de documento debe tener entre 4 y 30 caracteres")
    @Schema(description = "Número de documento", example = "8756432")
    private String documentNumber;

    @NotBlank(message = "El email es obligatorio")
    @Email(message = "Formato de email inválido")
    @Size(max = 120, message = "El email no debe exceder 120 caracteres")
    @Schema(description = "Correo electrónico de contacto", example = "maria.rojas@example.com")
    private String email;

    @Size(max = 25, message = "El teléfono no debe exceder 25 caracteres")
    @Pattern(regexp = "^[+\\d][\\d\\s-]{6,24}$",
            message = "Formato de teléfono inválido (use dígitos, espacios, guiones, y opcional +)")
    @Schema(description = "Teléfono de contacto", example = "+591 71234567")
    private String phone;

    @Schema(description = "Dirección opcional del usuario")
    private AddressDto address;

    @NotNull(message = "El estado es obligatorio")
    @Schema(description = "Estado del registro", example = "ACTIVE")
    private Status status = Status.ACTIVE;

    @Schema(description = "Fecha de creación en ISO-8601", example = "2025-10-29T15:30:00Z")
    private OffsetDateTime createdAt;

    @Schema(description = "Fecha de última actualización en ISO-8601", example = "2025-10-29T16:10:00Z")
    private OffsetDateTime updatedAt;

    @Schema(description = "Usuario que creó el registro", example = "librarian_admin")
    private String createdBy;

    @Schema(description = "Usuario que actualizó por última vez", example = "system")
    private String updatedBy;

    // Igual que en NotificationDto
    @Schema(description = "Dirección del microservicio que procesó la solicitud", example = "127.0.0.1:8085")
    private String serviceAddress;

    // ======= Constructores =======

    public RegistrationDto() {
        // Requerido por Jackson
    }

    public RegistrationDto(int registrationId, String firstName, String lastName, Role role,
                           DocumentType documentType, String documentNumber, String email,
                           String phone, AddressDto address, Status status,
                           OffsetDateTime createdAt, OffsetDateTime updatedAt,
                           String createdBy, String updatedBy, String serviceAddress) {
        this.registrationId = registrationId;
        this.firstName = firstName;
        this.lastName = lastName;
        this.role = role;
        this.documentType = documentType;
        this.documentNumber = documentNumber;
        this.email = email;
        this.phone = phone;
        this.address = address;
        this.status = status;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.createdBy = createdBy;
        this.updatedBy = updatedBy;
        this.serviceAddress = serviceAddress;
    }

    // ======= Getters y Setters =======

    public int getRegistrationId() { return registrationId; }
    public void setRegistrationId(int registrationId) { this.registrationId = registrationId; }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public Role getRole() { return role; }
    public void setRole(Role role) { this.role = role; }

    public DocumentType getDocumentType() { return documentType; }
    public void setDocumentType(DocumentType documentType) { this.documentType = documentType; }

    public String getDocumentNumber() { return documentNumber; }
    public void setDocumentNumber(String documentNumber) { this.documentNumber = documentNumber; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public AddressDto getAddress() { return address; }
    public void setAddress(AddressDto address) { this.address = address; }

    public Status getStatus() { return status; }
    public void setStatus(Status status) { this.status = status; }

    public OffsetDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(OffsetDateTime createdAt) { this.createdAt = createdAt; }

    public OffsetDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(OffsetDateTime updatedAt) { this.updatedAt = updatedAt; }

    public String getCreatedBy() { return createdBy; }
    public void setCreatedBy(String createdBy) { this.createdBy = createdBy; }

    public String getUpdatedBy() { return updatedBy; }
    public void setUpdatedBy(String updatedBy) { this.updatedBy = updatedBy; }

    public String getServiceAddress() { return serviceAddress; }
    public void setServiceAddress(String serviceAddress) { this.serviceAddress = serviceAddress; }

    @Override
    public String toString() {
        return "RegistrationDto[" +
                "registrationId=" + registrationId +
                ", firstName=" + firstName +
                ", lastName=" + lastName +
                ", role=" + role +
                ", documentType=" + documentType +
                ", documentNumber=" + documentNumber +
                ", email=" + email +
                ", status=" + status +
                ']';
    }

    // ======= Tipos auxiliares (internos para no crear más archivos) =======

    @Schema(description = "Rol del usuario dentro del sistema")
    public enum Role { CLIENT, LIBRARIAN }

    @Schema(description = "Tipo de documento de identidad")
    public enum DocumentType { CI, PASSPORT, OTHER }

    @Schema(description = "Estado del registro")
    public enum Status { ACTIVE, INACTIVE, SUSPENDED }

    @Schema(description = "Dirección postal del usuario")
    public static class AddressDto {
        @Size(max = 120) @Schema(example = "Av. Siempre Viva 742")
        private String line1;
        @Size(max = 120) @Schema(example = "Depto. 4B")
        private String line2;
        @Size(max = 60)  @Schema(example = "La Paz")
        private String city;
        @Size(max = 60)  @Schema(example = "La Paz")
        private String state;
        @Size(max = 12)  @Schema(example = "0000")
        private String zipCode;
        @Size(max = 60)  @Schema(example = "BO")
        private String country;

        public AddressDto() { }

        public AddressDto(String line1, String line2, String city, String state, String zipCode, String country) {
            this.line1 = line1;
            this.line2 = line2;
            this.city = city;
            this.state = state;
            this.zipCode = zipCode;
            this.country = country;
        }

        public String getLine1() { return line1; }
        public void setLine1(String line1) { this.line1 = line1; }

        public String getLine2() { return line2; }
        public void setLine2(String line2) { this.line2 = line2; }

        public String getCity() { return city; }
        public void setCity(String city) { this.city = city; }

        public String getState() { return state; }
        public void setState(String state) { this.state = state; }

        public String getZipCode() { return zipCode; }
        public void setZipCode(String zipCode) { this.zipCode = zipCode; }

        public String getCountry() { return country; }
        public void setCountry(String country) { this.country = country; }
    }
}
