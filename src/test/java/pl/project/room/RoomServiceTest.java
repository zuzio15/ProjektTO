package pl.project.room;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import java.util.List;
import java.util.Optional;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomServiceTest {
    @Mock
    private RoomRepository roomRepository;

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
        roomService.deleteRoom(1L);
        verify(roomRepository).deleteById(1L);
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
}