package pl.project.room;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import pl.project.doctor.Doctor;
import pl.project.doctor.Specialization;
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
class RoomServiceTest {
    @Mock
    private RoomRepository roomRepository;

    @Mock
    private ShiftRepository shiftRepository;

    @InjectMocks
    private RoomService roomService;

    @Test
    void getAllRooms() {
        List<Room> rooms = List.of(
                new Room("101"),
                new Room("102")
        );
        when(roomRepository.findAll()).thenReturn(rooms);
        List<Room> result = roomService.getAllRooms();
        assertEquals(2, result.size());
        assertEquals("101", result.get(0).getRoomNumber());
        verify(roomRepository).findAll();
    }

    @Test
    void getRoomById() {
        Room room = new Room("101");
        room.setId(1L);
        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));
        Room result = roomService.getRoomById(1L);
        assertEquals(1L, result.getId());
        assertEquals("101", result.getRoomNumber());
    }

    @Test
    void getMissingRoomById() {
        when(roomRepository.findById(99L)).thenReturn(Optional.empty());
        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> roomService.getRoomById(99L)
        );
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
    }

    @Test
    void addRoomWhenValid() {
        Room input = new Room("  A-12  ");
        input.setId(999L);
        when(roomRepository.existsByRoomNumber("A-12")).thenReturn(false);
        when(roomRepository.save(any(Room.class))).thenAnswer(invocation -> invocation.getArgument(0));
        Room saved = roomService.addRoom(input);
        assertNull(saved.getId());
        assertEquals("A-12", saved.getRoomNumber());
        verify(roomRepository).existsByRoomNumber("A-12");
        verify(roomRepository).save(input);
    }

    @Test
    void addRoomWhenRoomNumberAlreadyExists() {
        Room input = new Room("101");
        when(roomRepository.existsByRoomNumber("101")).thenReturn(true);
        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> roomService.addRoom(input)
        );
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(roomRepository, never()).save(any());
    }

    @Test
    void deleteRoomWhenExists() {
        when(roomRepository.existsById(1L)).thenReturn(true);
        when(shiftRepository.existsByRoomId(1L)).thenReturn(false);
        roomService.deleteRoom(1L);
        verify(shiftRepository).existsByRoomId(1L);
        verify(roomRepository).deleteById(1L);
    }

    @Test
    void deleteRoomWhenHasShifts() {
        when(roomRepository.existsById(1L)).thenReturn(true);
        when(shiftRepository.existsByRoomId(1L)).thenReturn(true);
        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> roomService.deleteRoom(1L)
        );
        assertEquals(HttpStatus.CONFLICT, ex.getStatusCode());
        verify(roomRepository, never()).deleteById(any());
    }

    @Test
    void deleteRoomWhenMissing() {
        when(roomRepository.existsById(99L)).thenReturn(false);
        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> roomService.deleteRoom(99L)
        );
        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verify(roomRepository, never()).deleteById(any());
    }

    @Test
    void getRoomShiftsWhenRoomExists() {
        Doctor doctor = new Doctor("Jan", "Kowalski", "5425740", Specialization.CARDIOLOGY);
        doctor.setId(1L);
        Room room = new Room("101");
        room.setId(2L);
        Shift shift = new Shift(doctor, room, LocalDate.of(2026, 5, 10), LocalTime.of(8, 0), LocalTime.of(12, 0));
        shift.setId(10L);

        when(roomRepository.existsById(2L)).thenReturn(true);
        when(shiftRepository.findByRoomIdOrderByDateAscStartTimeAsc(2L)).thenReturn(List.of(shift));

        List<Shift> result = roomService.getRoomShifts(2L);

        assertEquals(1, result.size());
        assertEquals(10L, result.get(0).getId());
        verify(shiftRepository).findByRoomIdOrderByDateAscStartTimeAsc(2L);
    }

    @Test
    void getRoomShiftsWhenRoomMissing() {
        when(roomRepository.existsById(99L)).thenReturn(false);

        ResponseStatusException ex = assertThrows(
                ResponseStatusException.class,
                () -> roomService.getRoomShifts(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, ex.getStatusCode());
        verifyNoInteractions(shiftRepository);
    }
}