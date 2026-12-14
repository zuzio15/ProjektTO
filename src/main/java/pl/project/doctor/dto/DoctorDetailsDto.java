package pl.project.doctor.dto;

import pl.project.doctor.Specialization;

public record DoctorDetailsDto(
        Long id,
        String firstName,
        String lastName,
        String pwzNumber,
        Specialization specialization
) {
}
