package pl.project.patient.dto;

public record PatientListItemDto(
        Long id,
        String firstName,
        String lastName,
        String pesel
) {
}
