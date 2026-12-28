package pl.project.doctor.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pl.project.room.dto.RoomListItemDto;

import java.time.LocalDate;
import java.time.LocalTime;

public record DoctorShiftDto(
        Long id,
        RoomListItemDto room,
        @Schema(type = "string", format = "date", example = "2026-05-10")
        LocalDate date,
        @Schema(type = "string", example = "08:00")
        LocalTime startTime,
        @Schema(type = "string", example = "16:00")
        LocalTime endTime
) {
}
