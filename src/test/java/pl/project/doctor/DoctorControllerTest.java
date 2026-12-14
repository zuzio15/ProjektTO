package pl.project.doctor;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import pl.project.exception.GlobalExceptionHandler;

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
        DoctorController controller = new DoctorController(doctorService, new DoctorMapper());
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
        when(doctorService.getDoctorById(2L)).thenReturn(doctor);

        mockMvc.perform(get("/api/doctors/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.firstName").value("Anna"))
                .andExpect(jsonPath("$.lastName").value("Nowak"))
                .andExpect(jsonPath("$.pwzNumber").value("3123456"))
                .andExpect(jsonPath("$.specialization").value("PEDIATRICS"));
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
}
