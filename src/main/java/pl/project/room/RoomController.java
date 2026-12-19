package pl.project.room;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.project.room.dto.CreateRoomDto;
import pl.project.room.dto.RoomDetailsDto;
import pl.project.room.dto.RoomListItemDto;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {
    private final RoomService roomService;
    private final RoomMapper roomMapper;

    public RoomController(RoomService roomService, RoomMapper roomMapper) {
        this.roomService = roomService;
        this.roomMapper = roomMapper;
    }

    @GetMapping
    public List<RoomListItemDto> getAll() {
        return roomService.getAllRooms().stream()
                .map(roomMapper::toListItemDto)
                .toList();
    }

    @GetMapping("/{id}")
    public RoomDetailsDto getById(@PathVariable Long id) {
        return roomMapper.toDetailsDto(roomService.getRoomById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RoomDetailsDto create(@Valid @RequestBody CreateRoomDto createRoomDto) {
        Room room = roomMapper.toEntity(createRoomDto);
        return roomMapper.toDetailsDto(roomService.addRoom(room));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        roomService.deleteRoom(id);
    }
}