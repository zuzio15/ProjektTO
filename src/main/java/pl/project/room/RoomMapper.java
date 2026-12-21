package pl.project.room;

import org.springframework.stereotype.Component;
import pl.project.room.dto.CreateRoomDto;
import pl.project.room.dto.RoomDetailsDto;
import pl.project.room.dto.RoomListItemDto;
import pl.project.room.dto.RoomShiftDto;

import java.util.List;

@Component
public class RoomMapper {

    public Room toEntity(CreateRoomDto dto) {
        return new Room(dto.roomNumber());
    }

    public RoomDetailsDto toDetailsDto(Room room) {
        return toDetailsDto(room, List.of());
    }

    public RoomDetailsDto toDetailsDto(Room room, List<RoomShiftDto> shifts) {
        return new RoomDetailsDto(
                room.getId(),
                room.getRoomNumber(),
                shifts
        );
    }

    public RoomListItemDto toListItemDto(Room room) {
        return new RoomListItemDto(
                room.getId(),
                room.getRoomNumber()
        );
    }
}
