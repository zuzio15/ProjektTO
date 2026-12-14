package pl.project.patient;

import org.springframework.stereotype.Component;
import pl.project.patient.dto.CreatePatientDto;
import pl.project.patient.dto.PatientDetailsDto;
import pl.project.patient.dto.PatientListItemDto;

@Component
public class PatientMapper {

    public Patient toEntity(CreatePatientDto dto) {
        return new Patient(
                dto.firstName(),
                dto.lastName(),
                dto.pesel()
        );
    }

    public PatientDetailsDto toDetailsDto(Patient patient) {
        return new PatientDetailsDto(
                patient.getId(),
                patient.getFirstName(),
                patient.getLastName(),
                patient.getPesel()
        );
    }

    public PatientListItemDto toListItemDto(Patient patient) {
        return new PatientListItemDto(
                patient.getId(),
                patient.getFirstName(),
                patient.getLastName(),
                patient.getPesel()
        );
    }
}
