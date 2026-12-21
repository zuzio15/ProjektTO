package pl.project.doctor;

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
import pl.project.exception.GlobalExceptionHandler;
import pl.project.room.Room;
import pl.project.room.RoomMapper;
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
class DoctorControllerTest {

    @Mock
    private DoctorService doctorService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        DoctorMapper doctorMapper = new DoctorMapper();
        ShiftMapper shiftMapper = new ShiftMapper(doctorMapper, new RoomMapper());
        DoctorController controller = new DoctorController(doctorService, doctorMapper, shiftMapper);
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldReturnListOfDoctorListItemDtos() throws Exception {
        Doctor doctor = new Doctor("Jan", "Kowalski", "5425740", Specialization.CARDIOLOGY);
        doctor.setId(1L);
        when(doctorService.getAllDoctors()).thenReturn(List.of(doctor));

        mockMvc.perform(get("/api/doctors"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Jan"))
                .andExpect(jsonPath("$[0].lastName").value("Kowalski"))
                .andExpect(jsonPath("$[0].pwzNumber").value("5425740"))
                .andExpect(jsonPath("$[0].specialization").value("CARDIOLOGY"));
    }

    @Test
    void shouldReturnDoctorDetailsDtoById() throws Exception {
        Doctor doctor = new Doctor("Anna", "Nowak", "3123456", Specialization.PEDIATRICS);
        doctor.setId(2L);
        Room room = new Room("B-05");
        room.setId(5L);
        Shift shift = new Shift(doctor, room, LocalDate.of(2026, 5, 10), LocalTime.of(8, 0), LocalTime.of(12, 0));
        shift.setId(11L);

        when(doctorService.getDoctorById(2L)).thenReturn(doctor);
        when(doctorService.getDoctorShifts(2L)).thenReturn(List.of(shift));

        mockMvc.perform(get("/api/doctors/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.firstName").value("Anna"))
                .andExpect(jsonPath("$.lastName").value("Nowak"))
                .andExpect(jsonPath("$.pwzNumber").value("3123456"))
                .andExpect(jsonPath("$.specialization").value("PEDIATRICS"))
                .andExpect(jsonPath("$.shifts.length()").value(1))
                .andExpect(jsonPath("$.shifts[0].id").value(11))
                .andExpect(jsonPath("$.shifts[0].room.id").value(5))
                .andExpect(jsonPath("$.shifts[0].room.roomNumber").value("B-05"))
                .andExpect(jsonPath("$.shifts[0].date").value("2026-05-10"))
                .andExpect(jsonPath("$.shifts[0].startTime").value("08:00:00"))
                .andExpect(jsonPath("$.shifts[0].endTime").value("12:00:00"));
    }

    @Test
    void shouldReturnDoctorShiftsById() throws Exception {
        Doctor doctor = new Doctor("Anna", "Nowak", "3123456", Specialization.PEDIATRICS);
        doctor.setId(2L);
        Room room = new Room("B-05");
        room.setId(5L);
        Shift shift = new Shift(doctor, room, LocalDate.of(2026, 5, 10), LocalTime.of(8, 0), LocalTime.of(12, 0));
        shift.setId(11L);

        when(doctorService.getDoctorShifts(2L)).thenReturn(List.of(shift));

        mockMvc.perform(get("/api/doctors/2/shifts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(11))
                .andExpect(jsonPath("$[0].room.roomNumber").value("B-05"))
                .andExpect(jsonPath("$[0].date").value("2026-05-10"));
    }

    @Test
    void shouldCreateDoctorFromCreateDoctorDtoAndReturnDetailsDto() throws Exception {
        Doctor saved = new Doctor("Jan", "Kowalski", "5425740", Specialization.CARDIOLOGY);
        saved.setId(4L);
        when(doctorService.addDoctor(any(Doctor.class))).thenReturn(saved);

        String requestBody = """
                {
                  "firstName": "Jan",
                  "lastName": "Kowalski",
                  "pwzNumber": "5425740",
                  "specialization": "CARDIOLOGY"
                }
                """;

        mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(4))
                .andExpect(jsonPath("$.firstName").value("Jan"))
                .andExpect(jsonPath("$.lastName").value("Kowalski"))
                .andExpect(jsonPath("$.pwzNumber").value("5425740"))
                .andExpect(jsonPath("$.specialization").value("CARDIOLOGY"));

        ArgumentCaptor<Doctor> captor = ArgumentCaptor.forClass(Doctor.class);
        verify(doctorService).addDoctor(captor.capture());
        assertNull(captor.getValue().getId());
        assertEquals("Jan", captor.getValue().getFirstName());
        assertEquals("Kowalski", captor.getValue().getLastName());
        assertEquals("5425740", captor.getValue().getPwzNumber());
        assertEquals(Specialization.CARDIOLOGY, captor.getValue().getSpecialization());
    }

    @Test
    void shouldReturnBadRequestWhenCreateDoctorDtoIsInvalid() throws Exception {
        String invalidBody = """
                {
                  "firstName": "",
                  "lastName": "",
                  "pwzNumber": "  ",
                  "specialization": null
                }
                """;

        mockMvc.perform(post("/api/doctors")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.firstName").exists())
                .andExpect(jsonPath("$.errors.lastName").exists())
                .andExpect(jsonPath("$.errors.pwzNumber").exists())
                .andExpect(jsonPath("$.errors.specialization").exists());

        verifyNoInteractions(doctorService);
    }

    @Test
    void shouldDeleteDoctor() throws Exception {
        mockMvc.perform(delete("/api/doctors/3"))
                .andExpect(status().isNoContent());

        verify(doctorService).deleteDoctor(3L);
    }

    @Test
    void shouldReturnConflictWhenDeletingDoctorWithShifts() throws Exception {
        doThrow(new ResponseStatusException(
                HttpStatus.CONFLICT,
                "Nie można usunąć lekarza o ID 3, ponieważ ma przypisane dyżury"))
                .when(doctorService).deleteDoctor(3L);

        mockMvc.perform(delete("/api/doctors/3"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.message").value(
                        "Nie można usunąć lekarza o ID 3, ponieważ ma przypisane dyżury"));
    }
}
