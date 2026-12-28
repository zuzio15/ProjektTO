package pl.project.shift;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.project.doctor.Doctor;
import pl.project.doctor.DoctorMapper;
import pl.project.doctor.Specialization;
import pl.project.exception.ConflictException;
import pl.project.exception.GlobalExceptionHandler;
import pl.project.exception.InvalidDataException;
import pl.project.exception.ResourceNotFoundException;
import pl.project.room.Room;
import pl.project.room.RoomMapper;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class ShiftControllerTest {

    @Mock
    private ShiftService shiftService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        ShiftMapper shiftMapper = new ShiftMapper(new DoctorMapper(), new RoomMapper());
        ShiftController controller = new ShiftController(shiftService, shiftMapper);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    private Shift sampleShift(Long id) {
        Doctor doctor = new Doctor("Jan", "Kowalski", "5425740", Specialization.CARDIOLOGY);
        doctor.setId(1L);
        Room room = new Room("A-12");
        room.setId(2L);
        Shift shift = new Shift(doctor, room, LocalDate.of(2026, 5, 10), LocalTime.of(8, 0), LocalTime.of(16, 0));
        shift.setId(id);
        return shift;
    }

    @Test
    void shouldReturnListOfShiftListItemDtos() throws Exception {
        when(shiftService.getAllShifts()).thenReturn(List.of(sampleShift(10L)));

        mockMvc.perform(get("/api/shifts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(10))
                .andExpect(jsonPath("$[0].doctor.id").value(1))
                .andExpect(jsonPath("$[0].doctor.firstName").value("Jan"))
                .andExpect(jsonPath("$[0].doctor.lastName").value("Kowalski"))
                .andExpect(jsonPath("$[0].doctor.pwzNumber").value("5425740"))
                .andExpect(jsonPath("$[0].doctor.specialization").value("CARDIOLOGY"))
                .andExpect(jsonPath("$[0].room.id").value(2))
                .andExpect(jsonPath("$[0].room.roomNumber").value("A-12"))
                .andExpect(jsonPath("$[0].date").value("2026-05-10"))
                .andExpect(jsonPath("$[0].startTime").value("08:00:00"))
                .andExpect(jsonPath("$[0].endTime").value("16:00:00"));
    }

    @Test
    void shouldReturnShiftDetailsDtoById() throws Exception {
        when(shiftService.getShiftById(10L)).thenReturn(sampleShift(10L));

        mockMvc.perform(get("/api/shifts/10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(10))
                .andExpect(jsonPath("$.doctor.id").value(1))
                .andExpect(jsonPath("$.doctor.pwzNumber").value("5425740"))
                .andExpect(jsonPath("$.room.id").value(2))
                .andExpect(jsonPath("$.room.roomNumber").value("A-12"))
                .andExpect(jsonPath("$.date").value("2026-05-10"))
                .andExpect(jsonPath("$.startTime").value("08:00:00"))
                .andExpect(jsonPath("$.endTime").value("16:00:00"));
    }

    @Test
    void shouldReturnNotFoundWhenShiftDoesNotExist() throws Exception {
        when(shiftService.getShiftById(99L))
                .thenThrow(new ResourceNotFoundException("Nie znaleziono dyżuru o ID: 99"));

        mockMvc.perform(get("/api/shifts/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.message").value("Nie znaleziono dyżuru o ID: 99"));
    }

    @Test
    void shouldCreateShiftFromCreateShiftDtoAndReturnDetailsDto() throws Exception {
        Shift saved = sampleShift(15L);
        when(shiftService.addShift(1L, 2L, LocalDate.of(2026, 5, 10), LocalTime.of(8, 0), LocalTime.of(16, 0)))
                .thenReturn(saved);

        String requestBody = """
                {
                  "doctorId": 1,
                  "roomId": 2,
                  "date": "2026-05-10",
                  "startTime": "08:00",
                  "endTime": "16:00"
                }
                """;

        mockMvc.perform(post("/api/shifts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(15))
                .andExpect(jsonPath("$.doctor.id").value(1))
                .andExpect(jsonPath("$.room.id").value(2))
                .andExpect(jsonPath("$.date").value("2026-05-10"))
                .andExpect(jsonPath("$.startTime").value("08:00:00"))
                .andExpect(jsonPath("$.endTime").value("16:00:00"));

        verify(shiftService).addShift(1L, 2L, LocalDate.of(2026, 5, 10), LocalTime.of(8, 0), LocalTime.of(16, 0));
    }

    @Test
    void shouldReturnBadRequestWhenCreateShiftDtoIsInvalid() throws Exception {
        String invalidBody = """
                {
                  "doctorId": null,
                  "roomId": null,
                  "date": null,
                  "startTime": null,
                  "endTime": null
                }
                """;

        mockMvc.perform(post("/api/shifts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.doctorId").exists())
                .andExpect(jsonPath("$.errors.roomId").exists())
                .andExpect(jsonPath("$.errors.date").exists())
                .andExpect(jsonPath("$.errors.startTime").exists())
                .andExpect(jsonPath("$.errors.endTime").exists());

        verifyNoInteractions(shiftService);
    }

    @Test
    void shouldReturnBadRequestWhenTimeFormatIsInvalid() throws Exception {
        String invalidTimeBody = """
                {
                  "doctorId": 1,
                  "roomId": 2,
                  "date": "2026-05-10",
                  "startTime": "25:99",
                  "endTime": "16:00"
                }
                """;

        mockMvc.perform(post("/api/shifts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidTimeBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));

        verifyNoInteractions(shiftService);
    }

    @Test
    void shouldReturnConflictWhenShiftCollides() throws Exception {
        when(shiftService.addShift(1L, 2L, LocalDate.of(2026, 5, 10), LocalTime.of(10, 0), LocalTime.of(14, 0)))
                .thenThrow(new ConflictException(
                        "Lekarz o ID 1 ma już przypisany dyżur w podanym przedziale czasowym"));

        String requestBody = """
                {
                  "doctorId": 1,
                  "roomId": 2,
                  "date": "2026-05-10",
                  "startTime": "10:00",
                  "endTime": "14:00"
                }
                """;

        mockMvc.perform(post("/api/shifts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value(
                        "Lekarz o ID 1 ma już przypisany dyżur w podanym przedziale czasowym"));
    }

    @Test
    void shouldReturnBadRequestWhenShiftTimeRangeIsInvalid() throws Exception {
        when(shiftService.addShift(1L, 2L, LocalDate.of(2026, 5, 10), LocalTime.of(16, 0), LocalTime.of(12, 0)))
                .thenThrow(new InvalidDataException(
                        "Godzina rozpoczęcia dyżuru musi być wcześniejsza niż godzina zakończenia"));

        String requestBody = """
                {
                  "doctorId": 1,
                  "roomId": 2,
                  "date": "2026-05-10",
                  "startTime": "16:00",
                  "endTime": "12:00"
                }
                """;

        mockMvc.perform(post("/api/shifts")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.message").value(
                        "Godzina rozpoczęcia dyżuru musi być wcześniejsza niż godzina zakończenia"));
    }

    @Test
    void shouldDeleteShift() throws Exception {
        mockMvc.perform(delete("/api/shifts/10"))
                .andExpect(status().isNoContent());

        verify(shiftService).deleteShift(10L);
    }

    @Test
    void shouldReturnNotFoundWhenDeletingMissingShift() throws Exception {
        doThrow(new ResourceNotFoundException("Nie znaleziono dyżuru o ID: 99"))
                .when(shiftService).deleteShift(99L);

        mockMvc.perform(delete("/api/shifts/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
