
package pl.project.patient;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.project.patient.dto.CreatePatientDto;
import pl.project.patient.dto.PatientDetailsDto;
import pl.project.patient.dto.PatientListItemDto;

import java.util.List;

@RestController
@RequestMapping("/api/patients")
public class PatientController {

    private final PatientService patientService;
    private final PatientMapper patientMapper;

    public PatientController(PatientService patientService, PatientMapper patientMapper) {
        this.patientService = patientService;
        this.patientMapper = patientMapper;
    }

    @GetMapping
    public List<PatientListItemDto> getAll() {
        return patientService.getAllPatients().stream()
                .map(patientMapper::toListItemDto)
                .toList();
    }

    @GetMapping("/{id}")
    public PatientDetailsDto getById(@PathVariable Long id) {
        return patientMapper.toDetailsDto(patientService.getPatientById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PatientDetailsDto create(@Valid @RequestBody CreatePatientDto createPatientDto) {
        Patient patient = patientMapper.toEntity(createPatientDto);
        return patientMapper.toDetailsDto(patientService.addPatient(patient));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        patientService.deletePatient(id);
    }
}
