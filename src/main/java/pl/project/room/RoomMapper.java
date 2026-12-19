package pl.project.room;

import org.springframework.stereotype.Component;
import pl.project.room.dto.CreateRoomDto;
import pl.project.room.dto.RoomDetailsDto;
import pl.project.room.dto.RoomListItemDto;

@Component
public class RoomMapper {

    public Room toEntity(CreateRoomDto dto) {
        return new Room(dto.roomNumber());
    }

    public RoomDetailsDto toDetailsDto(Room room) {
        return new RoomDetailsDto(
                room.getId(),
                room.getRoomNumber()
        );
    }

    public RoomListItemDto toListItemDto(Room room) {
        return new RoomListItemDto(
                room.getId(),
                room.getRoomNumber()
        );
    }
}
