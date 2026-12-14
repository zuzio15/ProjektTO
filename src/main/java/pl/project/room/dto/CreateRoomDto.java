package pl.project.room.dto;

import jakarta.validation.constraints.NotBlank;

public record CreateRoomDto(
        @NotBlank(message = "Numer gabinetu jest wymagany")
        String roomNumber
) {
}
