package pl.project.doctor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import pl.project.doctor.Specialization;

public record CreateDoctorDto(
        @NotBlank(message = "Imie jest wymagane")
        String firstName,

        @NotBlank(message = "Nazwisko jest wymagane")
        String lastName,

        @NotBlank(message = "Numer PWZ jest wymagany")
        String pwzNumber,

        @NotNull(message = "Specjalizacja jest wymagana")
        Specialization specialization
) {
}
