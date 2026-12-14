package pl.project.patient;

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
class PatientControllerTest {

    @Mock
    private PatientService patientService;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        PatientController controller = new PatientController(patientService, new PatientMapper());
        mockMvc = MockMvcBuilders.standaloneSetup(controller)
                .setControllerAdvice(new GlobalExceptionHandler())
                .build();
    }

    @Test
    void shouldReturnListOfPatientListItemDtos() throws Exception {
        Patient patient = new Patient("Jan", "Kowalski", "44051401458");
        patient.setId(1L);
        when(patientService.getAllPatients()).thenReturn(List.of(patient));

        mockMvc.perform(get("/api/patients"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].firstName").value("Jan"))
                .andExpect(jsonPath("$[0].lastName").value("Kowalski"))
                .andExpect(jsonPath("$[0].pesel").value("44051401458"));
    }

    @Test
    void shouldReturnPatientDetailsDtoById() throws Exception {
        Patient patient = new Patient("Anna", "Nowak", "02270803624");
        patient.setId(2L);
        when(patientService.getPatientById(2L)).thenReturn(patient);

        mockMvc.perform(get("/api/patients/2"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(2))
                .andExpect(jsonPath("$.firstName").value("Anna"))
                .andExpect(jsonPath("$.lastName").value("Nowak"))
                .andExpect(jsonPath("$.pesel").value("02270803624"));
    }

    @Test
    void shouldCreatePatientFromCreatePatientDtoAndReturnDetailsDto() throws Exception {
        Patient saved = new Patient("Anna", "Nowak", "44051401458");
        saved.setId(5L);
        when(patientService.addPatient(any(Patient.class))).thenReturn(saved);

        String requestBody = """
                {
                  "firstName": "Anna",
                  "lastName": "Nowak",
                  "pesel": "44051401458"
                }
                """;

        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(requestBody))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(5))
                .andExpect(jsonPath("$.firstName").value("Anna"))
                .andExpect(jsonPath("$.lastName").value("Nowak"))
                .andExpect(jsonPath("$.pesel").value("44051401458"));

        ArgumentCaptor<Patient> captor = ArgumentCaptor.forClass(Patient.class);
        verify(patientService).addPatient(captor.capture());
        assertNull(captor.getValue().getId());
        assertEquals("Anna", captor.getValue().getFirstName());
        assertEquals("Nowak", captor.getValue().getLastName());
        assertEquals("44051401458", captor.getValue().getPesel());
    }

    @Test
    void shouldReturnBadRequestWhenCreatePatientDtoIsInvalid() throws Exception {
        String invalidBody = """
                {
                  "firstName": "",
                  "lastName": "   ",
                  "pesel": ""
                }
                """;

        mockMvc.perform(post("/api/patients")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidBody))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.errors.firstName").exists())
                .andExpect(jsonPath("$.errors.lastName").exists())
                .andExpect(jsonPath("$.errors.pesel").exists());

        verifyNoInteractions(patientService);
    }

    @Test
    void shouldDeletePatient() throws Exception {
        mockMvc.perform(delete("/api/patients/3"))
                .andExpect(status().isNoContent());

        verify(patientService).deletePatient(3L);
    }
}
