
package pl.project.patient;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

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
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Nie znaleziono pacjenta o ID: " + id));
    }

    public Patient addPatient(Patient patient) {
        patient.setId(null);

        String pesel = patient.getPesel().trim();
        patient.setPesel(pesel);

        if (!isValidPesel(pesel)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Niepoprawny numer PESEL: " + pesel);
        }

        if (patientRepository.existsByPesel(patient.getPesel())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Pacjent o numerze PESEL " + patient.getPesel() + " już istnieje");
        }

        return patientRepository.save(patient);
    }

    public void deletePatient(Long id) {
        if (!patientRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Nie znaleziono pacjenta o ID: " + id);
        }

        patientRepository.deleteById(id);
    }

    private boolean isValidPesel(String pesel) {
        if (pesel == null || !pesel.matches("\\d{11}")) {
            return false;
        }

        int[] weights = {1, 3, 7, 9, 1, 3, 7, 9, 1, 3};

        int sum = 0;

        for (int i = 0; i < 10; i++) {
            int digit = pesel.charAt(i) - '0';
            sum += digit * weights[i];
        }

        int controlDigit = (10 - (sum % 10)) % 10;

        return controlDigit == (pesel.charAt(10) - '0');
    }
}
