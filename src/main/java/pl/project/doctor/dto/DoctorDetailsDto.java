package pl.project.doctor.dto;

import pl.project.doctor.Specialization;

import java.util.List;

public record DoctorDetailsDto(
        Long id,
        String firstName,
        String lastName,
        String pwzNumber,
        Specialization specialization,
        List<DoctorShiftDto> shifts
) {
}
