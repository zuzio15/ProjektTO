package pl.project.doctor;

import org.springframework.stereotype.Component;
import pl.project.doctor.dto.CreateDoctorDto;
import pl.project.doctor.dto.DoctorDetailsDto;
import pl.project.doctor.dto.DoctorListItemDto;
import pl.project.doctor.dto.DoctorShiftDto;

import java.util.List;

@Component
public class DoctorMapper {

    public Doctor toEntity(CreateDoctorDto dto) {
        return new Doctor(
                dto.firstName(),
                dto.lastName(),
                dto.pwzNumber(),
                dto.specialization()
        );
    }

    public DoctorDetailsDto toDetailsDto(Doctor doctor) {
        return toDetailsDto(doctor, List.of());
    }

    public DoctorDetailsDto toDetailsDto(Doctor doctor, List<DoctorShiftDto> shifts) {
        return new DoctorDetailsDto(
                doctor.getId(),
                doctor.getFirstName(),
                doctor.getLastName(),
                doctor.getPwzNumber(),
                doctor.getSpecialization(),
                shifts
        );
    }

    public DoctorListItemDto toListItemDto(Doctor doctor) {
        return new DoctorListItemDto(
                doctor.getId(),
                doctor.getFirstName(),
                doctor.getLastName(),
                doctor.getPwzNumber(),
                doctor.getSpecialization()
        );
    }
}
