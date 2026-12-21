package pl.project.shift;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import pl.project.doctor.Doctor;
import pl.project.doctor.DoctorRepository;
import pl.project.doctor.Specialization;
import pl.project.room.Room;
import pl.project.room.RoomRepository;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ShiftServiceTest {

    @Mock
    private ShiftRepository shiftRepository;

    @Mock
    private DoctorRepository doctorRepository;

    @Mock
    private RoomRepository roomRepository;

    @InjectMocks
    private ShiftService shiftService;

    private Doctor sampleDoctor(Long id) {
        Doctor doctor = new Doctor("Jan", "Kowalski", "5425740", Specialization.CARDIOLOGY);
        doctor.setId(id);
        return doctor;
    }

    private Room sampleRoom(Long id) {
        Room room = new Room("A-12");
        room.setId(id);
        return room;
    }

    @Test
    void getAllShifts() {
        Doctor doctor = sampleDoctor(1L);
        Room room = sampleRoom(1L);
        List<Shift> shifts = List.of(
                new Shift(doctor, room, LocalDate.of(2026, 5, 10), LocalTime.of(8, 0), LocalTime.of(12, 0)),
                new Shift(doctor, room, LocalDate.of(2026, 5, 10), LocalTime.of(12, 0), LocalTime.of(16, 0))
        );
        when(shiftRepository.findAllByOrderByDateAscStartTimeAsc()).thenReturn(shifts);

        List<Shift> result = shiftService.getAllShifts();

        assertEquals(2, result.size());
        assertEquals(LocalTime.of(8, 0), result.get(0).getStartTime());
        assertEquals(LocalTime.of(12, 0), result.get(1).getStartTime());
        verify(shiftRepository).findAllByOrderByDateAscStartTimeAsc();
    }

    @Test
    void getShiftById() {
        Shift shift = new Shift(
                sampleDoctor(1L),
                sampleRoom(2L),
                LocalDate.of(2026, 5, 10),
                LocalTime.of(8, 0),
                LocalTime.of(16, 0)
        );
        shift.setId(10L);
        when(shiftRepository.findById(10L)).thenReturn(Optional.of(shift));

        Shift result = shiftService.getShiftById(10L);

        assertEquals(10L, result.getId());
        assertEquals(1L, result.getDoctor().getId());
        assertEquals(2L, result.getRoom().getId());
    }

    @Test
    void getMissingShiftById() {
        when(shiftRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> shiftService.getShiftById(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void getShiftsByDoctorId() {
        Shift shift = new Shift(
                sampleDoctor(1L),
                sampleRoom(2L),
                LocalDate.of(2026, 5, 10),
                LocalTime.of(8, 0),
                LocalTime.of(12, 0)
        );
        when(shiftRepository.findByDoctorIdOrderByDateAscStartTimeAsc(1L)).thenReturn(List.of(shift));

        List<Shift> result = shiftService.getShiftsByDoctorId(1L);

        assertEquals(1, result.size());
        verify(shiftRepository).findByDoctorIdOrderByDateAscStartTimeAsc(1L);
    }

    @Test
    void getShiftsByRoomId() {
        Shift shift = new Shift(
                sampleDoctor(1L),
                sampleRoom(2L),
                LocalDate.of(2026, 5, 10),
                LocalTime.of(8, 0),
                LocalTime.of(12, 0)
        );
        when(shiftRepository.findByRoomIdOrderByDateAscStartTimeAsc(2L)).thenReturn(List.of(shift));

        List<Shift> result = shiftService.getShiftsByRoomId(2L);

        assertEquals(1, result.size());
        verify(shiftRepository).findByRoomIdOrderByDateAscStartTimeAsc(2L);
    }

    @Test
    void addShiftWhenValid() {
        Doctor doctor = sampleDoctor(1L);
        Room room = sampleRoom(2L);
        LocalDate date = LocalDate.of(2026, 5, 10);
        LocalTime start = LocalTime.of(8, 0);
        LocalTime end = LocalTime.of(16, 0);

        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(roomRepository.findById(2L)).thenReturn(Optional.of(room));
        when(shiftRepository.existsDoctorConflict(1L, date, start, end)).thenReturn(false);
        when(shiftRepository.existsRoomConflict(2L, date, start, end)).thenReturn(false);
        when(shiftRepository.save(any(Shift.class))).thenAnswer(invocation -> {
            Shift s = invocation.getArgument(0);
            s.setId(5L);
            return s;
        });

        Shift saved = shiftService.addShift(1L, 2L, date, start, end);

        assertEquals(5L, saved.getId());
        assertEquals(doctor, saved.getDoctor());
        assertEquals(room, saved.getRoom());
        assertEquals(date, saved.getDate());
        assertEquals(start, saved.getStartTime());
        assertEquals(end, saved.getEndTime());
        verify(shiftRepository).save(any(Shift.class));
    }

    @Test
    void addShiftWhenDoctorIdIsNull() {
        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> shiftService.addShift(null, 2L, LocalDate.of(2026, 5, 10), LocalTime.of(8, 0), LocalTime.of(12, 0))
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verifyNoInteractions(doctorRepository, roomRepository, shiftRepository);
    }

    @Test
    void addShiftWhenRoomIdIsNull() {
        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> shiftService.addShift(1L, null, LocalDate.of(2026, 5, 10), LocalTime.of(8, 0), LocalTime.of(12, 0))
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verifyNoInteractions(doctorRepository, roomRepository, shiftRepository);
    }

    @Test
    void addShiftWhenDateOrTimeIsNull() {
        LocalDate date = LocalDate.of(2026, 5, 10);
        LocalTime start = LocalTime.of(8, 0);
        LocalTime end = LocalTime.of(12, 0);

        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(
                ResponseStatusException.class,
                () -> shiftService.addShift(1L, 2L, null, start, end)
        ).getStatusCode());

        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(
                ResponseStatusException.class,
                () -> shiftService.addShift(1L, 2L, date, null, end)
        ).getStatusCode());

        assertEquals(HttpStatus.BAD_REQUEST, assertThrows(
                ResponseStatusException.class,
                () -> shiftService.addShift(1L, 2L, date, start, null)
        ).getStatusCode());

        verifyNoInteractions(doctorRepository, roomRepository, shiftRepository);
    }

    @Test
    void addShiftWhenStartTimeEqualsEndTime() {
        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> shiftService.addShift(1L, 2L, LocalDate.of(2026, 5, 10), LocalTime.of(10, 0), LocalTime.of(10, 0))
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verifyNoInteractions(doctorRepository, roomRepository, shiftRepository);
    }

    @Test
    void addShiftWhenStartTimeIsAfterEndTime() {
        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> shiftService.addShift(1L, 2L, LocalDate.of(2026, 5, 10), LocalTime.of(22, 0), LocalTime.of(6, 0))
        );

        assertEquals(HttpStatus.BAD_REQUEST, ex.getStatusCode());
        verifyNoInteractions(doctorRepository, roomRepository, shiftRepository);
    }

    @Test
    void addShiftWhenDoctorDoesNotExist() {
        when(doctorRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> shiftService.addShift(99L, 2L, LocalDate.of(2026, 5, 10), LocalTime.of(8, 0), LocalTime.of(12, 0))
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verifyNoInteractions(roomRepository, shiftRepository);
    }

    @Test
    void addShiftWhenRoomDoesNotExist() {
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(sampleDoctor(1L)));
        when(roomRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> shiftService.addShift(1L, 99L, LocalDate.of(2026, 5, 10), LocalTime.of(8, 0), LocalTime.of(12, 0))
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verifyNoInteractions(shiftRepository);
    }

    @Test
    void addShiftWhenDoctorHasConflict() {
        LocalDate date = LocalDate.of(2026, 5, 10);
        LocalTime start = LocalTime.of(10, 0);
        LocalTime end = LocalTime.of(14, 0);

        when(doctorRepository.findById(1L)).thenReturn(Optional.of(sampleDoctor(1L)));
        when(roomRepository.findById(2L)).thenReturn(Optional.of(sampleRoom(2L)));
        when(shiftRepository.existsDoctorConflict(1L, date, start, end)).thenReturn(true);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> shiftService.addShift(1L, 2L, date, start, end)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(shiftRepository, never()).save(any());
    }

    @Test
    void addShiftWhenRoomHasConflict() {
        LocalDate date = LocalDate.of(2026, 5, 10);
        LocalTime start = LocalTime.of(10, 0);
        LocalTime end = LocalTime.of(14, 0);

        when(doctorRepository.findById(1L)).thenReturn(Optional.of(sampleDoctor(1L)));
        when(roomRepository.findById(2L)).thenReturn(Optional.of(sampleRoom(2L)));
        when(shiftRepository.existsDoctorConflict(1L, date, start, end)).thenReturn(false);
        when(shiftRepository.existsRoomConflict(2L, date, start, end)).thenReturn(true);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> shiftService.addShift(1L, 2L, date, start, end)
        );

        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(shiftRepository, never()).save(any());
    }

    @Test
    void deleteShiftWhenExists() {
        when(shiftRepository.existsById(10L)).thenReturn(true);

        shiftService.deleteShift(10L);

        verify(shiftRepository).deleteById(10L);
    }

    @Test
    void deleteShiftWhenMissing() {
        when(shiftRepository.existsById(99L)).thenReturn(false);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> shiftService.deleteShift(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(shiftRepository, never()).deleteById(any());
    }
}
