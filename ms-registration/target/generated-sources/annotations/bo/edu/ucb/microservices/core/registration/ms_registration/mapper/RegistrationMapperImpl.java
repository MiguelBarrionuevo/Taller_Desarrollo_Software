package bo.edu.ucb.microservices.core.registration.ms_registration.mapper;

import bo.edu.ucb.microservices.core.registration.ms_registration.model.Registration;
import bo.edu.ucb.microservices.dto.registration.RegistrationDto;
import javax.annotation.processing.Generated;
import org.springframework.stereotype.Component;

@Generated(
    value = "org.mapstruct.ap.MappingProcessor",
    date = "2025-11-30T15:28:49-0400",
    comments = "version: 1.5.5.Final, compiler: javac, environment: Java 21.0.9 (Oracle Corporation)"
)
@Component
public class RegistrationMapperImpl implements RegistrationMapper {

    @Override
    public RegistrationDto entityToDto(Registration entity) {
        if ( entity == null ) {
            return null;
        }

        RegistrationDto registrationDto = new RegistrationDto();

        registrationDto.setRegistrationId( entity.getRegistrationId() );
        registrationDto.setFirstName( entity.getFirstName() );
        registrationDto.setLastName( entity.getLastName() );
        if ( entity.getRole() != null ) {
            registrationDto.setRole( Enum.valueOf( RegistrationDto.Role.class, entity.getRole() ) );
        }
        if ( entity.getDocumentType() != null ) {
            registrationDto.setDocumentType( Enum.valueOf( RegistrationDto.DocumentType.class, entity.getDocumentType() ) );
        }
        registrationDto.setDocumentNumber( entity.getDocumentNumber() );
        registrationDto.setEmail( entity.getEmail() );
        registrationDto.setPhone( entity.getPhone() );
        if ( entity.getStatus() != null ) {
            registrationDto.setStatus( Enum.valueOf( RegistrationDto.Status.class, entity.getStatus() ) );
        }

        return registrationDto;
    }

    @Override
    public Registration dtoToEntity(RegistrationDto dto) {
        if ( dto == null ) {
            return null;
        }

        Registration registration = new Registration();

        registration.setRegistrationId( dto.getRegistrationId() );
        registration.setFirstName( dto.getFirstName() );
        registration.setLastName( dto.getLastName() );
        if ( dto.getRole() != null ) {
            registration.setRole( dto.getRole().name() );
        }
        if ( dto.getDocumentType() != null ) {
            registration.setDocumentType( dto.getDocumentType().name() );
        }
        registration.setDocumentNumber( dto.getDocumentNumber() );
        registration.setEmail( dto.getEmail() );
        registration.setPhone( dto.getPhone() );

        return registration;
    }

    @Override
    public void updateEntityFromDto(RegistrationDto dto, Registration entity) {
        if ( dto == null ) {
            return;
        }

        entity.setFirstName( dto.getFirstName() );
        entity.setLastName( dto.getLastName() );
        if ( dto.getRole() != null ) {
            entity.setRole( dto.getRole().name() );
        }
        else {
            entity.setRole( null );
        }
        if ( dto.getDocumentType() != null ) {
            entity.setDocumentType( dto.getDocumentType().name() );
        }
        else {
            entity.setDocumentType( null );
        }
        entity.setDocumentNumber( dto.getDocumentNumber() );
        entity.setEmail( dto.getEmail() );
        entity.setPhone( dto.getPhone() );
    }
}
