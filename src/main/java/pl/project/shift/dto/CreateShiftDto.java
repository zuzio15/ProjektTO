package pl.project.shift.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalTime;

public record CreateShiftDto(
        @NotNull(message = "ID lekarza jest wymagane")
        Long doctorId,

        @NotNull(message = "ID gabinetu jest wymagane")
        Long roomId,

        @NotNull(message = "Dzień dyżuru jest wymagany")
        @Schema(type = "string", format = "date", example = "2026-05-10")
        LocalDate date,

        @NotNull(message = "Godzina rozpoczęcia dyżuru jest wymagana")
        @Schema(type = "string", example = "08:00")
        LocalTime startTime,

        @NotNull(message = "Godzina zakończenia dyżuru jest wymagana")
        @Schema(type = "string", example = "16:00")
        LocalTime endTime
) {
}
