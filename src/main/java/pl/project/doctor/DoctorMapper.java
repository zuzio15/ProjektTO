package pl.project.doctor;

import org.springframework.stereotype.Component;
import pl.project.doctor.dto.CreateDoctorDto;
import pl.project.doctor.dto.DoctorDetailsDto;
import pl.project.doctor.dto.DoctorListItemDto;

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
        return new DoctorDetailsDto(
                doctor.getId(),
                doctor.getFirstName(),
                doctor.getLastName(),
                doctor.getPwzNumber(),
                doctor.getSpecialization()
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
