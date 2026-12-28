package pl.project.room;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import pl.project.exception.ConflictException;
import pl.project.exception.ResourceNotFoundException;
import pl.project.shift.Shift;
import pl.project.shift.ShiftRepository;

import java.util.List;

@Service
public class RoomService {
    private final RoomRepository roomRepository;
    private final ShiftRepository shiftRepository;

    public RoomService(RoomRepository roomRepository, ShiftRepository shiftRepository) {
        this.roomRepository = roomRepository;
        this.shiftRepository = shiftRepository;
    }

    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    public Room getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Nie znaleziono gabinetu o ID: " + id));
    }

    public List<Shift> getRoomShifts(Long id) {
        if (!roomRepository.existsById(id)) {
            throw new ResourceNotFoundException("Nie znaleziono gabinetu o ID: " + id);
        }
        return shiftRepository.findByRoomIdOrderByDateAscStartTimeAsc(id);
    }

    public Room addRoom(Room room) {
        room.setId(null);
        String roomNumber = room.getRoomNumber().trim();
        room.setRoomNumber(roomNumber);
        if (roomRepository.existsByRoomNumber(roomNumber)) {
            throw new ConflictException("Gabinet o oznaczeniu " + roomNumber + " już istnieje");
        }
        return roomRepository.save(room);
    }

    @Transactional
    public void deleteRoom(Long id) {
        if (!roomRepository.existsById(id)) {
            throw new ResourceNotFoundException("Nie znaleziono gabinetu o ID: " + id);
        }
        if (shiftRepository.existsByRoomId(id)) {
            throw new ConflictException(
                    "Nie można usunąć gabinetu o ID " + id + ", ponieważ ma przypisane dyżury");
        }
        roomRepository.deleteById(id);
    }
}