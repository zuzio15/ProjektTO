package pl.project.room.dto;

import java.util.List;

public record RoomDetailsDto(
        Long id,
        String roomNumber,
        List<RoomShiftDto> shifts
) {
}
