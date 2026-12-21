package pl.project.room;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import pl.project.room.dto.CreateRoomDto;
import pl.project.room.dto.RoomDetailsDto;
import pl.project.room.dto.RoomListItemDto;
import pl.project.room.dto.RoomShiftDto;
import pl.project.shift.ShiftMapper;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
public class RoomController {
    private final RoomService roomService;
    private final RoomMapper roomMapper;
    private final ShiftMapper shiftMapper;

    public RoomController(RoomService roomService, RoomMapper roomMapper, ShiftMapper shiftMapper) {
        this.roomService = roomService;
        this.roomMapper = roomMapper;
        this.shiftMapper = shiftMapper;
    }

    @GetMapping
    public List<RoomListItemDto> getAll() {
        return roomService.getAllRooms().stream()
                .map(roomMapper::toListItemDto)
                .toList();
    }

    @GetMapping("/{id}")
    public RoomDetailsDto getById(@PathVariable Long id) {
        Room room = roomService.getRoomById(id);
        List<RoomShiftDto> shifts = roomService.getRoomShifts(id).stream()
                .map(shiftMapper::toRoomShiftDto)
                .toList();
        return roomMapper.toDetailsDto(room, shifts);
    }

    @GetMapping("/{id}/shifts")
    public List<RoomShiftDto> getShifts(@PathVariable Long id) {
        return roomService.getRoomShifts(id).stream()
                .map(shiftMapper::toRoomShiftDto)
                .toList();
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