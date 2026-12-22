package pl.project.shift;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import pl.project.doctor.Doctor;
import pl.project.doctor.DoctorRepository;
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
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Nie znaleziono dyżuru o ID: " + id));
    }

    public List<Shift> getShiftsByDoctorId(Long doctorId) {
        return shiftRepository.findByDoctorIdOrderByDateAscStartTimeAsc(doctorId);
    }

    public List<Shift> getShiftsByRoomId(Long roomId) {
        return shiftRepository.findByRoomIdOrderByDateAscStartTimeAsc(roomId);
    }

    @Transactional
    public Shift addShift(Long doctorId, Long roomId, LocalDate date, LocalTime startTime, LocalTime endTime) {
        if (doctorId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID lekarza jest wymagane");
        }
        if (roomId == null) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "ID gabinetu jest wymagane");
        }
        if (date == null || startTime == null || endTime == null) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST, "Dzień oraz godziny rozpoczęcia i zakończenia dyżuru są wymagane");
        }
        if (!startTime.isBefore(endTime)) {
            throw new ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Godzina rozpoczęcia dyżuru musi być wcześniejsza niż godzina zakończenia");
        }

        Doctor doctor = doctorRepository.findById(doctorId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Nie znaleziono lekarza o ID: " + doctorId));

        Room room = roomRepository.findById(roomId)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Nie znaleziono gabinetu o ID: " + roomId));

        if (shiftRepository.existsDoctorConflict(doctorId, date, startTime, endTime)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Lekarz o ID " + doctorId + " ma już przypisany dyżur w podanym przedziale czasowym");
        }

        if (shiftRepository.existsRoomConflict(roomId, date, startTime, endTime)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT,
                    "Gabinet o ID " + roomId + " jest już zajęty w podanym przedziale czasowym");
        }

        Shift shift = new Shift(doctor, room, date, startTime, endTime);
        return shiftRepository.save(shift);
    }

    @Transactional
    public void deleteShift(Long id) {
        if (!shiftRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Nie znaleziono dyżuru o ID: " + id);
        }
        shiftRepository.deleteById(id);
    }
}
