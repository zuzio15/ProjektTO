package pl.project.shift.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pl.project.doctor.dto.DoctorListItemDto;
import pl.project.room.dto.RoomListItemDto;

import java.time.LocalDate;
import java.time.LocalTime;

public record ShiftListItemDto(
        Long id,
        DoctorListItemDto doctor,
        RoomListItemDto room,
        @Schema(type = "string", format = "date", example = "2026-05-10")
        LocalDate date,
        @Schema(type = "string", example = "08:00")
        LocalTime startTime,
        @Schema(type = "string", example = "16:00")
        LocalTime endTime
) {
}
