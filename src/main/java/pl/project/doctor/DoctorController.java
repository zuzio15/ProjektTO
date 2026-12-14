package pl.project.doctor;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.project.doctor.dto.CreateDoctorDto;
import pl.project.doctor.dto.DoctorDetailsDto;
import pl.project.doctor.dto.DoctorListItemDto;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;
    private final DoctorMapper doctorMapper;

    public DoctorController(DoctorService doctorService, DoctorMapper doctorMapper) {
        this.doctorService = doctorService;
        this.doctorMapper = doctorMapper;
    }

    @GetMapping
    public List<DoctorListItemDto> getAll() {
        return doctorService.getAllDoctors().stream()
                .map(doctorMapper::toListItemDto)
                .toList();
    }

    @GetMapping("/{id}")
    public DoctorDetailsDto getById(@PathVariable Long id) {
        return doctorMapper.toDetailsDto(doctorService.getDoctorById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public DoctorDetailsDto create(@Valid @RequestBody CreateDoctorDto createDoctorDto) {
        Doctor doctor = doctorMapper.toEntity(createDoctorDto);
        return doctorMapper.toDetailsDto(doctorService.addDoctor(doctor));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        doctorService.deleteDoctor(id);
    }
}