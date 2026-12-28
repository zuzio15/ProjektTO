package pl.project.shift;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.project.doctor.Doctor;
import pl.project.doctor.DoctorRepository;
import pl.project.exception.ConflictException;
import pl.project.exception.InvalidDataException;
import pl.project.exception.ResourceNotFoundException;
import pl.project.room.Room;
import pl.project.room.RoomRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class ShiftService {

    private final ShiftRepository shiftRepository;
    private final DoctorRepository doctorRepository;
    private final RoomRepository roomRepository;

    public ShiftService(
            ShiftRepository shiftRepository,
            DoctorRepository doctorRepository,
            RoomRepository roomRepository
    ) {
        this.shiftRepository = shiftRepository;
        this.doctorRepository = doctorRepository;
        this.roomRepository = roomRepository;
    }

    public List<Shift> getAllShifts() {
        return shiftRepository.findAllByOrderByDateAscStartTimeAsc();
    }

    public Shift getShiftById(Long id) {
        return shiftRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nie znaleziono dyżuru o ID: " + id));
    }

    @Transactional
    public Shift addShift(Long doctorId, Long roomId, LocalDate date, LocalTime startTime, LocalTime endTime) {
        if (doctorId == null) {
            throw new InvalidDataException("ID lekarza jest wymagane");
        }
        if (roomId == null) {
            throw new InvalidDataException("ID gabinetu jest wymagane");
        }
        if (date == null || startTime == null || endTime == null) {
            throw new InvalidDataException(
                    "Dzień oraz godziny rozpoczęcia i zakończenia dyżuru są wymagane");
        }
        if (!startTime.isBefore(endTime)) {
            throw new InvalidDataException(
                    "Godzina rozpoczęcia dyżuru musi być wcześniejsza niż godzina zakończenia");
        }

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nie znaleziono lekarza o ID: " + doctorId));

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nie znaleziono gabinetu o ID: " + roomId));

        boolean doctorHasConflict = shiftRepository.findByDoctorIdAndDate(doctorId, date).stream()
                .anyMatch(existing -> existing.overlapsWith(date, startTime, endTime));
        if (doctorHasConflict) {
            throw new ConflictException(
                    "Lekarz o ID " + doctorId + " ma już przypisany dyżur w podanym przedziale czasowym");
        }

        boolean roomHasConflict = shiftRepository.findByRoomIdAndDate(roomId, date).stream()
                .anyMatch(existing -> existing.overlapsWith(date, startTime, endTime));
        if (roomHasConflict) {
            throw new ConflictException(
                    "Gabinet o ID " + roomId + " jest już zajęty w podanym przedziale czasowym");
        }

        Shift shift = new Shift(doctor, room, date, startTime, endTime);
        return shiftRepository.save(shift);
    }

    @Transactional
    public void deleteShift(Long id) {
        if (!shiftRepository.existsById(id)) {
            throw new ResourceNotFoundException("Nie znaleziono dyżuru o ID: " + id);
        }
        shiftRepository.deleteById(id);
    }
}
