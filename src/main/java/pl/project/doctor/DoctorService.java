package pl.project.doctor;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pl.project.shift.Shift;
import pl.project.shift.ShiftRepository;

import java.util.List;

@Service
public class DoctorService {
    private final DoctorRepository doctorRepository;
    private final ShiftRepository shiftRepository;

    public DoctorService(DoctorRepository doctorRepository, ShiftRepository shiftRepository) {
        this.doctorRepository = doctorRepository;
        this.shiftRepository = shiftRepository;
    }

    public List<Doctor> getAllDoctors() {
        return doctorRepository.findAll();
    }

    public Doctor getDoctorById(Long id) {
        return doctorRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Nie znaleziono lekarza o ID: " + id));
    }

    public List<Shift> getDoctorShifts(Long id) {
        if (!doctorRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Nie znaleziono lekarza o ID: " + id);
        }
        return shiftRepository.findByDoctorIdOrderByDateAscStartTimeAsc(id);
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

    @Transactional
    public void deleteDoctor(Long id) {
        if (!doctorRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Nie znaleziono lekarza o ID: " + id);
        }
        if (shiftRepository.existsByDoctorId(id)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Nie można usunąć lekarza o ID " + id + ", ponieważ ma przypisane dyżury");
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
