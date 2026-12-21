package pl.project.room;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.server.ResponseStatusException;
import pl.project.doctor.Doctor;
import pl.project.doctor.DoctorMapper;
import pl.project.doctor.Specialization;
import pl.project.exception.GlobalExceptionHandler;
import pl.project.shift.Shift;
import pl.project.shift.ShiftMapper;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class RoomControllerTest {

    @Mock
    private RoomService roomService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        RoomMapper roomMapper = new RoomMapper();
        ShiftMapper shiftMapper = new ShiftMapper(new DoctorMapper(), roomMapper);
        RoomController controller = new RoomController(roomService, roomMapper, shiftMapper);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldReturnListOfRoomListItemDtos() throws Exception {
        Room room = new Room("A-12");
        room.setId(1L);
        when(roomService.getAllRooms()).thenReturn(List.of(room));

        mockMvc.perform(get("/api/rooms"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].roomNumber").value("A-12"));
    }

    @Test
    void shouldReturnRoomDetailsDtoById() throws Exception {
        Room room = new Room("B-05");
        room.setId(2L);
        Doctor doctor = new Doctor("Jan", "Kowalski", "5425740", Specialization.CARDIOLOGY);
        doctor.setId(1L);
        Shift shift = new Shift(doctor, room, LocalDate.of(2026, 5, 10), LocalTime.of(8, 0), LocalTime.of(12, 0));
        shift.setId(12L);

        when(roomService.getRoomById(2L)).thenReturn(room);
        when(roomService.getRoomShifts(2L)).thenReturn(List.of(shift));

        mockMvc.perform(get("/api/rooms/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.roomNumber").value("B-05"))
                .andExpect(jsonPath("$.shifts.length()").value(1))
                .andExpect(jsonPath("$.shifts[0].id").value(12))
                .andExpect(jsonPath("$.shifts[0].doctor.id").value(1))
                .andExpect(jsonPath("$.shifts[0].doctor.firstName").value("Jan"))
                .andExpect(jsonPath("$.shifts[0].doctor.lastName").value("Kowalski"))
                .andExpect(jsonPath("$.shifts[0].doctor.pwzNumber").value("5425740"))
                .andExpect(jsonPath("$.shifts[0].doctor.specialization").value("CARDIOLOGY"))
                .andExpect(jsonPath("$.shifts[0].date").value("2026-05-10"))
                .andExpect(jsonPath("$.shifts[0].startTime").value("08:00:00"))
                .andExpect(jsonPath("$.shifts[0].endTime").value("12:00:00"));
    }

    @Test
    void shouldReturnRoomShiftsById() throws Exception {
        Room room = new Room("B-05");
        room.setId(2L);
        Doctor doctor = new Doctor("Jan", "Kowalski", "5425740", Specialization.CARDIOLOGY);
        doctor.setId(1L);
        Shift shift = new Shift(doctor, room, LocalDate.of(2026, 5, 10), LocalTime.of(8, 0), LocalTime.of(12, 0));
        shift.setId(12L);

        when(roomService.getRoomShifts(2L)).thenReturn(List.of(shift));

        mockMvc.perform(get("/api/rooms/2/shifts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(12))
                .andExpect(jsonPath("$[0].doctor.pwzNumber").value("5425740"))
                .andExpect(jsonPath("$[0].date").value("2026-05-10"));
    }

    @Test
    void shouldCreateRoomFromCreateRoomDtoAndReturnDetailsDto() throws Exception {
        Room saved = new Room("A-12");
        saved.setId(7L);
        when(roomService.addRoom(any(Room.class))).thenReturn(saved);

        String requestBody = """
                {
                  "roomNumber": "A-12"
                }
                """;

        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(7))
                .andExpect(jsonPath("$.roomNumber").value("A-12"));

        ArgumentCaptor<Room> captor = ArgumentCaptor.forClass(Room.class);
        verify(roomService).addRoom(captor.capture());
        assertNull(captor.getValue().getId());
        assertEquals("A-12", captor.getValue().getRoomNumber());
    }

    @Test
    void shouldReturnBadRequestWhenCreateRoomDtoIsInvalid() throws Exception {
        String invalidBody = """
                {
                  "roomNumber": "   "
                }
                """;

        mockMvc.perform(post("/api/rooms")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.roomNumber").exists());

        verifyNoInteractions(roomService);
    }

    @Test
    void shouldDeleteRoom() throws Exception {
        mockMvc.perform(delete("/api/rooms/3"))
                .andExpect(status().isNoContent());

        verify(roomService).deleteRoom(3L);
    }

    @Test
    void shouldReturnConflictWhenDeletingRoomWithShifts() throws Exception {
        doThrow(new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Nie można usunąć gabinetu o ID 3, ponieważ ma przypisane dyżury"))
                .when(roomService).deleteRoom(3L);

        mockMvc.perform(delete("/api/rooms/3"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value(
                        "Nie można usunąć gabinetu o ID 3, ponieważ ma przypisane dyżury"));
    }
}
