package pl.project.doctor;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import pl.project.room.Room;
import pl.project.shift.Shift;
import pl.project.shift.ShiftRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
    class DoctorServiceTest {

        @Mock
        private DoctorRepository doctorRepository;

        @Mock
        private ShiftRepository shiftRepository;

        @InjectMocks
        private DoctorService doctorService;

        @Test
        void getAllDoctors() {
            List<Doctor> doctors = List.of(
                    new Doctor("Jan", "Kowalski", "5425740", Specialization.CARDIOLOGY),
                    new Doctor("Anna", "Nowak", "3123456", Specialization.PEDIATRICS)
            );
            when(doctorRepository.findAll()).thenReturn(doctors);

            List<Doctor> result = doctorService.getAllDoctors();

            assertEquals(2, result.size());
            assertEquals("5425740", result.get(0).getPwzNumber());
            verify(doctorRepository).findAll();
        }

        @Test
        void getDoctorById() {
            Doctor doctor = new Doctor("Jan", "Kowalski", "5425740", Specialization.CARDIOLOGY);
            doctor.setId(1L);
            when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));

            Doctor result = doctorService.getDoctorById(1L);

            assertEquals(1L, result.getId());
            assertEquals("Kowalski", result.getLastName());
        }

        @Test
        void getMissingDoctorById() {
            when(doctorRepository.findById(99L)).thenReturn(Optional.empty());

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> doctorService.getDoctorById(99L)
            );

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        }

        @Test
        void addDoctorWhenValid() {
            Doctor input = new Doctor("Jan", "Kowalski", "  5425740  ", Specialization.CARDIOLOGY);
            input.setId(999L);

            when(doctorRepository.existsByPwzNumber("5425740")).thenReturn(false);
            when(doctorRepository.save(any(Doctor.class))).thenAnswer(invocation -> invocation.getArgument(0));

            Doctor saved = doctorService.addDoctor(input);

            assertNull(saved.getId());
            assertEquals("5425740", saved.getPwzNumber());
            verify(doctorRepository).existsByPwzNumber("5425740");
            verify(doctorRepository).save(input);
        }

        @ParameterizedTest
        @ValueSource(strings = {
                "1234567",  // zła cyfra kontrolna
                "0000000",  // zaczyna się od zera
                "542574",   // za krótki (6 cyfr)
                "54257400", // za długi (8 cyfr)
                "542574a",  // niedozwolony znak
                "1000101",  // reszta z dzielenia przez 11 wynosi 10
                "   "       // same spacje
        })
        void addDoctorWhenPwzIsInvalid(String invalidPwz) {
            Doctor input = new Doctor("Jan", "Kowalski", invalidPwz, Specialization.CARDIOLOGY);

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> doctorService.addDoctor(input)
            );

            assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
            verifyNoInteractions(doctorRepository);
        }

        @Test
        void addDoctorWhenPwzAlreadyExists() {
            Doctor input = new Doctor("Jan", "Kowalski", "5425740", Specialization.CARDIOLOGY);
            when(doctorRepository.existsByPwzNumber("5425740")).thenReturn(true);

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> doctorService.addDoctor(input)
            );

            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            verify(doctorRepository, never()).save(any());
        }

        @Test
        void deleteDoctorWhenExists() {
            when(doctorRepository.existsById(1L)).thenReturn(true);
            when(shiftRepository.existsByDoctorId(1L)).thenReturn(false);

            doctorService.deleteDoctor(1L);

            verify(shiftRepository).existsByDoctorId(1L);
            verify(doctorRepository).deleteById(1L);
        }

        @Test
        void deleteDoctorWhenHasShifts() {
            when(doctorRepository.existsById(1L)).thenReturn(true);
            when(shiftRepository.existsByDoctorId(1L)).thenReturn(true);

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> doctorService.deleteDoctor(1L)
            );

            assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
            verify(doctorRepository, never()).deleteById(any());
        }

        @Test
        void deleteDoctorWhenMissing() {
            when(doctorRepository.existsById(99L)).thenReturn(false);

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> doctorService.deleteDoctor(99L)
            );

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verify(doctorRepository, never()).deleteById(any());
        }

        @Test
        void getDoctorShiftsWhenDoctorExists() {
            Doctor doctor = new Doctor("Jan", "Kowalski", "5425740", Specialization.CARDIOLOGY);
            doctor.setId(1L);
            Room room = new Room("A-12");
            room.setId(2L);
            Shift shift = new Shift(doctor, room, LocalDate.of(2026, 5, 10), LocalTime.of(8, 0), LocalTime.of(12, 0));
            shift.setId(10L);

            when(doctorRepository.existsById(1L)).thenReturn(true);
            when(shiftRepository.findByDoctorIdOrderByDateAscStartTimeAsc(1L)).thenReturn(List.of(shift));

            List<Shift> result = doctorService.getDoctorShifts(1L);

            assertEquals(1, result.size());
            assertEquals(10L, result.get(0).getId());
            verify(shiftRepository).findByDoctorIdOrderByDateAscStartTimeAsc(1L);
        }

        @Test
        void getDoctorShiftsWhenDoctorMissing() {
            when(doctorRepository.existsById(99L)).thenReturn(false);

            ResponseStatusException ex = assertThrows(
                    ResponseStatusException.class,
                    () -> doctorService.getDoctorShifts(99L)
            );

            assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
            verifyNoInteractions(shiftRepository);
        }
    }
