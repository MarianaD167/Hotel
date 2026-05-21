package hotel.controllers;

import hotel.entities.Room;
import hotel.entities.RoomType;
import hotel.repositories.RoomRepository;
import hotel.repositories.RoomTypeRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RoomControllerTest {

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private RoomTypeRepository roomTypeRepository;

    @InjectMocks
    private RoomController roomController;

    private Room room;
    private RoomType roomType;

    @BeforeEach
    void setUp() {
        roomType = new RoomType();
        roomType.setId(1L);
        roomType.setTypeName("Standard");

        room = new Room();
        room.setId(1L);
        room.setRoomNumber("101");
        room.setRoomType(roomType);
        room.setFloor(1);
        room.setStatus("Available");
    }

    @Test
    void testGetAllRooms() {
        // Arrange
        when(roomRepository.findAll()).thenReturn(Arrays.asList(room));

        // Act
        List<Room> rooms = roomController.getAllRooms();

        // Assert
        assertEquals(1, rooms.size());
        assertEquals("101", rooms.get(0).getRoomNumber());
        verify(roomRepository, times(1)).findAll();
    }

    @Test
    void testGetRoomById_Found() {
        // Arrange
        when(roomRepository.findById(1L)).thenReturn(Optional.of(room));

        // Act
        ResponseEntity<Room> response = roomController.getRoomById(1L);

        // Assert
        assertEquals(HttpStatus.OK, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("101", response.getBody().getRoomNumber());
    }

    @Test
    void testGetRoomById_NotFound() {
        // Arrange
        when(roomRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<Room> response = roomController.getRoomById(99L);

        // Assert
        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
    }

    @Test
    void testCreateRoom_Success() {
        // Arrange
        RoomController.RoomRequest request = new RoomController.RoomRequest();
        request.setRoomNumber("102");
        request.setRoomTypeId(1L);
        request.setFloor(1);
        request.setStatus("Available");

        when(roomTypeRepository.findById(1L)).thenReturn(Optional.of(roomType));
        when(roomRepository.save(any(Room.class))).thenAnswer(invocation -> {
            Room savedRoom = invocation.getArgument(0);
            savedRoom.setId(2L);
            return savedRoom;
        });

        // Act
        ResponseEntity<?> response = roomController.createRoom(request);

        // Assert
        assertEquals(HttpStatus.CREATED, response.getStatusCode());
        Room savedRoom = (Room) response.getBody();
        assertNotNull(savedRoom);
        assertEquals("102", savedRoom.getRoomNumber());
        assertEquals(1L, savedRoom.getRoomType().getId());
    }

    @Test
    void testCreateRoom_RoomTypeNotFound() {
        // Arrange
        RoomController.RoomRequest request = new RoomController.RoomRequest();
        request.setRoomTypeId(99L);

        when(roomTypeRepository.findById(99L)).thenReturn(Optional.empty());

        // Act
        ResponseEntity<?> response = roomController.createRoom(request);

        // Assert
        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertEquals("Тип кімнати з таким ID не знайдено", response.getBody());
    }
}