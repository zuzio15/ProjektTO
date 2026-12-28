package pl.project.doctor;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.project.doctor.dto.CreateDoctorDto;
import pl.project.doctor.dto.DoctorDetailsDto;
import pl.project.doctor.dto.DoctorListItemDto;
import pl.project.doctor.dto.DoctorShiftDto;
import pl.project.shift.ShiftMapper;

import java.util.List;

@RestController
@RequestMapping("/api/doctors")
public class DoctorController {

    private final DoctorService doctorService;
    private final DoctorMapper doctorMapper;
    private final ShiftMapper shiftMapper;

    public DoctorController(DoctorService doctorService, DoctorMapper doctorMapper, ShiftMapper shiftMapper) {
        this.doctorService = doctorService;
        this.doctorMapper = doctorMapper;
        this.shiftMapper = shiftMapper;
    }

    @GetMapping
    public List<DoctorListItemDto> getAll() {
        return doctorService.getAllDoctors().stream()
                .map(doctorMapper::toListItemDto)
                .toList();
    }

    @GetMapping("/{id}")
    public DoctorDetailsDto getById(@PathVariable Long id) {
        Doctor doctor = doctorService.getDoctorById(id);
        List<DoctorShiftDto> shifts = doctorService.getDoctorShifts(id).stream()
                .map(shiftMapper::toDoctorShiftDto)
                .toList();
        return doctorMapper.toDetailsDto(doctor, shifts);
    }

    @GetMapping("/{id}/shifts")
    public List<DoctorShiftDto> getShifts(@PathVariable Long id) {
        return doctorService.getDoctorShifts(id).stream()
                .map(shiftMapper::toDoctorShiftDto)
                .toList();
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