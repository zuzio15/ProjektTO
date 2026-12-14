package pl.project.patient.dto;

public record PatientDetailsDto(
        Long id,
        String firstName,
        String lastName,
        String pesel
) {
}
