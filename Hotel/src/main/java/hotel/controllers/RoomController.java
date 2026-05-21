package hotel.controllers;

import hotel.entities.Room;
import hotel.repositories.RoomRepository;
import hotel.repositories.RoomTypeRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/rooms")
@RequiredArgsConstructor(onConstructor_ = {@Autowired})
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Rooms", description = "API для управління кімнатами готелю")
public class RoomController {

    private final RoomRepository roomRepository;
    private final RoomTypeRepository roomTypeRepository;

    @Data
    public static class RoomRequest {
        private String roomNumber;
        private Long roomTypeId;
        private Integer floor;
        private String status;
    }

    @Operation(summary = "Отримати всі кімнати")
    @GetMapping
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    @Operation(summary = "Отримати кімнату за ID")
    @GetMapping("/{id}")
    public ResponseEntity<Room> getRoomById(@Parameter(description = "ID кімнати") @PathVariable Long id) {
        return roomRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Знайти кімнати за статусом", description = "Наприклад: Available, Occupied, Cleaning")
    @GetMapping("/status/{status}")
    public List<Room> getRoomsByStatus(@Parameter(description = "Статус кімнати") @PathVariable String status) {
        return roomRepository.findByStatus(status);
    }

    @Operation(summary = "Створити нову кімнату", description = "Доступно лише для ADMIN")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<?> createRoom(@RequestBody RoomRequest request) {
        var roomType = roomTypeRepository.findById(request.getRoomTypeId());

        if (roomType.isEmpty()) {
            return ResponseEntity.badRequest().body("Тип кімнати з таким ID не знайдено");
        }

        Room room = new Room();
        room.setRoomNumber(request.getRoomNumber());
        room.setRoomType(roomType.get());
        room.setFloor(request.getFloor());
        if (request.getStatus() != null) {
            room.setStatus(request.getStatus());
        }

        Room savedRoom = roomRepository.save(room);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedRoom);
    }

    @Operation(summary = "Оновити інформацію про кімнату")
    @PutMapping("/{id}")
    public ResponseEntity<Room> updateRoom(@Parameter(description = "ID кімнати") @PathVariable Long id, @RequestBody Room roomDetails) {
        return roomRepository.findById(id).map(existingRoom -> {
            existingRoom.setRoomNumber(roomDetails.getRoomNumber());
            existingRoom.setFloor(roomDetails.getFloor());
            existingRoom.setStatus(roomDetails.getStatus());
            existingRoom.setRoomType(roomDetails.getRoomType());
            return ResponseEntity.ok(roomRepository.save(existingRoom));
        }).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Видалити кімнату", description = "Доступно лише для ADMIN")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteRoom(@Parameter(description = "ID кімнати") @PathVariable Long id) {
        if (roomRepository.existsById(id)) {
            roomRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}