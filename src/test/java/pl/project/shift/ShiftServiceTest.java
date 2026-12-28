package pl.project.shift;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import pl.project.doctor.Doctor;
import pl.project.doctor.DoctorRepository;
import pl.project.doctor.Specialization;
import pl.project.exception.ConflictException;
import pl.project.exception.InvalidDataException;
import pl.project.exception.ResourceNotFoundException;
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

        assertThrows(
                ResourceNotFoundException.class,
                () -> shiftService.getShiftById(99L)
        );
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
        when(shiftRepository.findByDoctorIdAndDate(1L, date)).thenReturn(List.of());
        when(shiftRepository.findByRoomIdAndDate(2L, date)).thenReturn(List.of());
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

    @ParameterizedTest
    @CsvSource({
            "06:00, 08:00", // kończy się dokładnie w momencie startu istniejącego (08:00-12:00)
            "12:00, 16:00", // zaczyna się dokładnie w momencie zakończenia istniejącego
            "06:00, 07:30", // całkowicie przed
            "13:00, 17:00"  // całkowicie po
    })
    void addShiftWhenTimeDoesNotOverlap(String startStr, String endStr) {
        Doctor doctor = sampleDoctor(1L);
        Room room = sampleRoom(2L);
        LocalDate date = LocalDate.of(2026, 5, 10);
        Shift existing = new Shift(doctor, room, date, LocalTime.of(8, 0), LocalTime.of(12, 0));

        LocalTime newStart = LocalTime.parse(startStr);
        LocalTime newEnd = LocalTime.parse(endStr);

        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(roomRepository.findById(2L)).thenReturn(Optional.of(room));
        when(shiftRepository.findByDoctorIdAndDate(1L, date)).thenReturn(List.of(existing));
        when(shiftRepository.findByRoomIdAndDate(2L, date)).thenReturn(List.of(existing));
        when(shiftRepository.save(any(Shift.class))).thenAnswer(invocation -> invocation.getArgument(0));

        Shift saved = shiftService.addShift(1L, 2L, date, newStart, newEnd);

        assertEquals(newStart, saved.getStartTime());
        assertEquals(newEnd, saved.getEndTime());
        verify(shiftRepository).save(any(Shift.class));
    }

    @Test
    void addShiftWhenDoctorIdIsNull() {
        assertThrows(
                InvalidDataException.class,
                () -> shiftService.addShift(null, 2L, LocalDate.of(2026, 5, 10), LocalTime.of(8, 0), LocalTime.of(12, 0))
        );

        verifyNoInteractions(doctorRepository, roomRepository, shiftRepository);
    }

    @Test
    void addShiftWhenRoomIdIsNull() {
        assertThrows(
                InvalidDataException.class,
                () -> shiftService.addShift(1L, null, LocalDate.of(2026, 5, 10), LocalTime.of(8, 0), LocalTime.of(12, 0))
        );

        verifyNoInteractions(doctorRepository, roomRepository, shiftRepository);
    }

    @Test
    void addShiftWhenDateOrTimeIsNull() {
        LocalDate date = LocalDate.of(2026, 5, 10);
        LocalTime start = LocalTime.of(8, 0);
        LocalTime end = LocalTime.of(12, 0);

        assertThrows(
                InvalidDataException.class,
                () -> shiftService.addShift(1L, 2L, null, start, end)
        );

        assertThrows(
                InvalidDataException.class,
                () -> shiftService.addShift(1L, 2L, date, null, end)
        );

        assertThrows(
                InvalidDataException.class,
                () -> shiftService.addShift(1L, 2L, date, start, null)
        );

        verifyNoInteractions(doctorRepository, roomRepository, shiftRepository);
    }

    @Test
    void addShiftWhenStartTimeEqualsEndTime() {
        assertThrows(
                InvalidDataException.class,
                () -> shiftService.addShift(1L, 2L, LocalDate.of(2026, 5, 10), LocalTime.of(10, 0), LocalTime.of(10, 0))
        );

        verifyNoInteractions(doctorRepository, roomRepository, shiftRepository);
    }

    @Test
    void addShiftWhenStartTimeIsAfterEndTime() {
        assertThrows(
                InvalidDataException.class,
                () -> shiftService.addShift(1L, 2L, LocalDate.of(2026, 5, 10), LocalTime.of(22, 0), LocalTime.of(6, 0))
        );

        verifyNoInteractions(doctorRepository, roomRepository, shiftRepository);
    }

    @Test
    void addShiftWhenDoctorDoesNotExist() {
        when(doctorRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> shiftService.addShift(99L, 2L, LocalDate.of(2026, 5, 10), LocalTime.of(8, 0), LocalTime.of(12, 0))
        );

        verifyNoInteractions(roomRepository, shiftRepository);
    }

    @Test
    void addShiftWhenRoomDoesNotExist() {
        when(doctorRepository.findById(1L)).thenReturn(Optional.of(sampleDoctor(1L)));
        when(roomRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(
                ResourceNotFoundException.class,
                () -> shiftService.addShift(1L, 99L, LocalDate.of(2026, 5, 10), LocalTime.of(8, 0), LocalTime.of(12, 0))
        );

        verifyNoInteractions(shiftRepository);
    }

    @ParameterizedTest
    @CsvSource({
            "08:00, 12:00", // identyczny przedział
            "10:00, 14:00", // nachodzi na koniec
            "06:00, 10:00", // nachodzi na początek
            "09:00, 11:00", // zawiera się wewnątrz
            "07:00, 15:00"  // obejmuje cały istniejący dyżur
    })
    void addShiftWhenDoctorHasOverlappingShiftInAnotherRoom(String startStr, String endStr) {
        Doctor doctor = sampleDoctor(1L);
        Room existingRoom = sampleRoom(1L);
        Room newRoom = sampleRoom(2L);
        LocalDate date = LocalDate.of(2026, 5, 10);
        Shift existing = new Shift(doctor, existingRoom, date, LocalTime.of(8, 0), LocalTime.of(12, 0));

        when(doctorRepository.findById(1L)).thenReturn(Optional.of(doctor));
        when(roomRepository.findById(2L)).thenReturn(Optional.of(newRoom));
        when(shiftRepository.findByDoctorIdAndDate(1L, date)).thenReturn(List.of(existing));

        assertThrows(
                ConflictException.class,
                () -> shiftService.addShift(1L, 2L, date, LocalTime.parse(startStr), LocalTime.parse(endStr))
        );

        verify(shiftRepository, never()).save(any());
    }

    @ParameterizedTest
    @CsvSource({
            "08:00, 12:00", // identyczny przedział
            "11:00, 15:00", // nachodzi na koniec
            "06:00, 09:00", // nachodzi na początek
            "09:00, 11:00", // zawiera się wewnątrz
            "07:00, 13:00"  // obejmuje cały istniejący dyżur
    })
    void addShiftWhenRoomHasOverlappingShiftWithAnotherDoctor(String startStr, String endStr) {
        Doctor existingDoctor = sampleDoctor(1L);
        Doctor newDoctor = sampleDoctor(2L);
        Room room = sampleRoom(2L);
        LocalDate date = LocalDate.of(2026, 5, 10);
        Shift existing = new Shift(existingDoctor, room, date, LocalTime.of(8, 0), LocalTime.of(12, 0));

        when(doctorRepository.findById(2L)).thenReturn(Optional.of(newDoctor));
        when(roomRepository.findById(2L)).thenReturn(Optional.of(room));
        when(shiftRepository.findByDoctorIdAndDate(2L, date)).thenReturn(List.of());
        when(shiftRepository.findByRoomIdAndDate(2L, date)).thenReturn(List.of(existing));

        assertThrows(
                ConflictException.class,
                () -> shiftService.addShift(2L, 2L, date, LocalTime.parse(startStr), LocalTime.parse(endStr))
        );

        verify(shiftRepository, never()).save(any());
    }

    @Test
    void doesNotOverlapOnDifferentDate() {
        Shift shift = new Shift(
                sampleDoctor(1L),
                sampleRoom(2L),
                LocalDate.of(2026, 5, 10),
                LocalTime.of(8, 0),
                LocalTime.of(12, 0)
        );

        assertFalse(shift.overlapsWith(LocalDate.of(2026, 5, 11), LocalTime.of(8, 0), LocalTime.of(12, 0)));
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

        assertThrows(
                ResourceNotFoundException.class,
                () -> shiftService.deleteShift(99L)
        );

        verify(shiftRepository, never()).deleteById(any());
    }
}
