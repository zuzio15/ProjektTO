
package pl.project.patient;

import org.springframework.stereotype.Service;
import pl.project.exception.ConflictException;
import pl.project.exception.InvalidDataException;
import pl.project.exception.ResourceNotFoundException;

import java.util.List;

@Service
public class PatientService {

    private final PatientRepository patientRepository;

    public PatientService(PatientRepository patientRepository) {
        this.patientRepository = patientRepository;
    }

    public List<Patient> getAllPatients() {
        return patientRepository.findAll();
    }

    public Patient getPatientById(Long id) {
        return patientRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nie znaleziono pacjenta o ID: " + id));
    }

    public Patient addPatient(Patient patient) {
        patient.setId(null);

        String pesel = patient.getPesel() == null ? null : patient.getPesel().trim();
        patient.setPesel(pesel);

        if (!PeselValidator.isValid(pesel)) {
            throw new InvalidDataException("Niepoprawny numer PESEL: " + pesel);
        }

        if (patientRepository.existsByPesel(patient.getPesel())) {
            throw new ConflictException(
                    "Pacjent o numerze PESEL " + patient.getPesel() + " już istnieje");
        }

        return patientRepository.save(patient);
    }

    public void deletePatient(Long id) {
        if (!patientRepository.existsById(id)) {
            throw new ResourceNotFoundException("Nie znaleziono pacjenta o ID: " + id);
        }

        patientRepository.deleteById(id);
    }
}
