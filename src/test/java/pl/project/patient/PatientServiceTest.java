package pl.project.patient;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PatientServiceTest {

    @Mock
    private PatientRepository patientRepository;

    @InjectMocks
    private PatientService patientService;

    private Patient patient;

    @BeforeEach
    void setUp() {
        patient = new Patient();
        patient.setId(1L);
        patient.setFirstName("Jan");
        patient.setLastName("Kowalski");
        patient.setPesel("44051401458");
    }

    // GET ALL PATIENTS

    @Test
    void shouldReturnAllPatients() {
        // given
        List<Patient> patients = List.of(patient);
        when(patientRepository.findAll()).thenReturn(patients);

        // when
        List<Patient> result = patientService.getAllPatients();

        // then
        assertEquals(1, result.size());
        assertEquals(patient, result.get(0));
        verify(patientRepository).findAll();
    }

    // GET PATIENT BY ID

    @Test
    void shouldReturnPatientById() {
        // given
        when(patientRepository.findById(1L))
                .thenReturn(Optional.of(patient));

        // when
        Patient result = patientService.getPatientById(1L);

        // then
        assertEquals(patient, result);
        verify(patientRepository).findById(1L);
    }

    @Test
    void shouldThrowExceptionWhenPatientNotFound() {
        // given
        when(patientRepository.findById(1L))
                .thenReturn(Optional.empty());

        // when
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> patientService.getPatientById(1L)
        );

        // then
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(patientRepository).findById(1L);
    }

    // ADD PATIENT

    @Test
    void shouldAddPatient() {
        // given
        when(patientRepository.existsByPesel("44051401458"))
                .thenReturn(false);

        when(patientRepository.save(any(Patient.class)))
                .thenReturn(patient);

        // when
        Patient result = patientService.addPatient(patient);

        // then
        assertEquals(patient, result);
        verify(patientRepository).existsByPesel("44051401458");
        verify(patientRepository).save(patient);
    }

    @Test
    void shouldSetIdToNullWhenAddingPatient() {
        // given
        patient.setId(10L);

        when(patientRepository.existsByPesel("44051401458"))
                .thenReturn(false);

        when(patientRepository.save(any(Patient.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // when
        Patient result = patientService.addPatient(patient);

        // then
        assertNull(result.getId());
        verify(patientRepository).save(patient);
    }

    @Test
    void shouldTrimPeselWhenAddingPatient() {
        // given
        patient.setPesel(" 44051401458 ");

        when(patientRepository.existsByPesel("44051401458"))
                .thenReturn(false);

        when(patientRepository.save(any(Patient.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // when
        Patient result = patientService.addPatient(patient);

        // then
        assertEquals("44051401458", result.getPesel());
        verify(patientRepository).existsByPesel("44051401458");
    }

    @Test
    void shouldThrowExceptionWhenPeselIsInvalid() {
        // given
        patient.setPesel("12345678901");

        // when
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> patientService.addPatient(patient)
        );

        // then
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(patientRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenPeselHasLessThan11Digits() {
        // given
        patient.setPesel("1234567890");

        // when
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> patientService.addPatient(patient)
        );

        // then
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(patientRepository, never()).save(any());
    }

    @Test
    void shouldThrowExceptionWhenPeselContainsLetters() {
        // given
        patient.setPesel("4405140145A");

        // when
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> patientService.addPatient(patient)
        );

        // then
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verify(patientRepository, never()).save(any());
    }

    @ParameterizedTest
    @ValueSource(strings = {
            "95851500016", // 1895-05-15
            "00222900016", // 2000-02-29 (rok przestępny)
            "02270803624"  // 2002-07-08
    })
    void shouldAddPatientWithValidPeselFromDifferentCenturies(String validPesel) {
        // given
        patient.setPesel(validPesel);
        when(patientRepository.existsByPesel(validPesel)).thenReturn(false);
        when(patientRepository.save(any(Patient.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        // when
        Patient result = patientService.addPatient(patient);

        // then
        assertEquals(validPesel, result.getPesel());
        verify(patientRepository).existsByPesel(validPesel);
        verify(patientRepository).save(patient);
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {
            "   ",         // same spacje
            "00000000000", // same zera mimo poprawnej cyfry kontrolnej
            "99131500011", // nieistniejący miesiąc 13
            "99043100019", // 31 kwietnia nie istnieje
            "99023000010", // 30 lutego nie istnieje
            "00022900010", // 29 lutego 1900 (rok nieprzestępny)
            "23222900015", // 29 lutego 2023 (rok nieprzestępny)
            "99251400019", // data urodzenia z przyszłości (2099-05-14)
            "50451500013"  // data urodzenia z przyszłości (2150-05-15)
    })
    void shouldThrowExceptionWhenPeselHasInvalidDateOrIsBlank(String invalidPesel) {
        // given
        patient.setPesel(invalidPesel);

        // when
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> patientService.addPatient(patient)
        );

        // then
        assertEquals(HttpStatus.BAD_REQUEST, exception.getStatusCode());
        verifyNoInteractions(patientRepository);
    }

    @Test
    void shouldThrowExceptionWhenPeselAlreadyExists() {
        // given
        when(patientRepository.existsByPesel("44051401458"))
                .thenReturn(true);

        // when
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> patientService.addPatient(patient)
        );

        // then
        assertEquals(HttpStatus.CONFLICT, exception.getStatusCode());
        verify(patientRepository, never()).save(any());
    }

    // DELETE PATIENT

    @Test
    void shouldDeletePatient() {
        // given
        when(patientRepository.existsById(1L))
                .thenReturn(true);

        // when
        patientService.deletePatient(1L);

        // then
        verify(patientRepository).existsById(1L);
        verify(patientRepository).deleteById(1L);
    }

    @Test
    void shouldThrowExceptionWhenDeletingNonExistingPatient() {
        // given
        when(patientRepository.existsById(1L))
                .thenReturn(false);

        // when
        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> patientService.deletePatient(1L)
        );

        // then
        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(patientRepository, never()).deleteById(anyLong());
    }
}
