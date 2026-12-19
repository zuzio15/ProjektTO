package pl.project.doctor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class DoctorService {
    private final DoctorRepository doctorRepository;

    public DoctorService(DoctorRepository doctorRepository) {
        this.doctorRepository = doctorRepository;
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    public Doctor getDoctorById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Nie znaleziono lekarza o ID: " + id));
    }

    public Doctor addDoctor(Doctor doctor) {
        doctor.setId(null);
        String pwz = doctor.getPwzNumber().trim();
        doctor.setPwzNumber(pwz);

        if (!isValidPwz(pwz)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Niepoprawny numer PWZ: " + pwz);
        }

        if (doctorRepository.existsByPwzNumber(doctor.getPwzNumber())) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Lekarz o numerze PWZ " + doctor.getPwzNumber() + " już istnieje");
        }

        return doctorRepository.save(doctor);
    }

    public void deleteDoctor(Long id) {
        if (!doctorRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Nie znaleziono lekarza o ID: " + id);
        }
        doctorRepository.deleteById(id);
    }

    private boolean isValidPwz(String pwz) {
        if (!pwz.matches("^[1-9]\\d{6}$")) {
            return false;
        }

        int sum = 0;
        for (int i = 1; i < 7; i++) {
            int digit = pwz.charAt(i) - '0';
            sum += digit * i;
        }

        int checkDigit = pwz.charAt(0) - '0';
        return (sum % 11) == checkDigit;
    }
}
