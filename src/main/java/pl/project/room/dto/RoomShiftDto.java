package pl.project.room.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import pl.project.doctor.dto.DoctorListItemDto;

import java.time.LocalDate;
import java.time.LocalTime;

public record RoomShiftDto(
        Long id,
        DoctorListItemDto doctor,
        @Schema(type = "string", format = "date", example = "2026-05-10")
        LocalDate date,
        @Schema(type = "string", example = "08:00")
        LocalTime startTime,
        @Schema(type = "string", example = "16:00")
        LocalTime endTime
) {
}
