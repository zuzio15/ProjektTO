package pl.project.doctor.dto;

import pl.project.doctor.Specialization;

public record DoctorListItemDto(
        Long id,
        String firstName,
        String lastName,
        String pwzNumber,
        Specialization specialization
) {
}
