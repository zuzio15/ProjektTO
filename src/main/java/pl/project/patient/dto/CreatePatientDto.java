package pl.project.patient.dto;

import jakarta.validation.constraints.NotBlank;

public record CreatePatientDto(
        @NotBlank(message = "Imie jest wymagane")
        String firstName,

        @NotBlank(message = "Nazwisko jest wymagane")
        String lastName,

        @NotBlank(message = "Pesel jest wymagany")
        String pesel
) {
}
