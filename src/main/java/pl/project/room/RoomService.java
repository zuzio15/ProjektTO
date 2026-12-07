package pl.project.room;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;

@Service
public class RoomService {
    private final RoomRepository roomRepository;

    public RoomService(RoomRepository roomRepository) {
        this.roomRepository = roomRepository;
    }

    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    public Room getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND, "Nie znaleziono gabinetu o ID: " + id));
    }

    public Room addRoom(Room room) {
        room.setId(null);
        String roomNumber = room.getRoomNumber().trim();
        room.setRoomNumber(roomNumber);
        if (roomRepository.existsByRoomNumber(roomNumber)) {
            throw new ResponseStatusException(
                    HttpStatus.CONFLICT, "Gabinet o oznaczeniu " + roomNumber + " już istnieje");
        }
        return roomRepository.save(room);
    }

    public void deleteRoom(Long id) {
        if (!roomRepository.existsById(id)) {
            throw new ResponseStatusException(
                    HttpStatus.NOT_FOUND, "Nie znaleziono gabinetu o ID: " + id);
        }
        roomRepository.deleteById(id);
    }
}