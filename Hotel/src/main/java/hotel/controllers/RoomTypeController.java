package hotel.controllers;

import hotel.entities.RoomType;
import hotel.repositories.RoomTypeRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/room-types")
@RequiredArgsConstructor(onConstructor_ = {@Autowired})
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Room Types", description = "API для управління типами кімнат")
public class RoomTypeController {

    private final RoomTypeRepository roomTypeRepository;

    @Operation(summary = "Отримати всі типи кімнат")
    @GetMapping
    public List<RoomType> getAllRoomTypes() {
        return roomTypeRepository.findAll();
    }

    @Operation(summary = "Отримати тип кімнати за ID")
    @GetMapping("/{id}")
    public ResponseEntity<RoomType> getRoomTypeById(@Parameter(description = "ID типу кімнати") @PathVariable Long id) {
        return roomTypeRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Створити новий тип кімнати", description = "Доступно лише для ADMIN")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoomType> createRoomType(@RequestBody RoomType roomType) {
        roomType.setId(null);
        RoomType savedRoomType = roomTypeRepository.save(roomType);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedRoomType);
    }

    @Operation(summary = "Оновити інформацію про тип кімнати", description = "Доступно лише для ADMIN")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<RoomType> updateRoomType(@Parameter(description = "ID типу кімнати") @PathVariable Long id, @RequestBody RoomType roomTypeDetails) {
        return roomTypeRepository.findById(id).map(existing -> {
            existing.setTypeName(roomTypeDetails.getTypeName());
            existing.setBasePrice(roomTypeDetails.getBasePrice());
            existing.setDescription(roomTypeDetails.getDescription());
            existing.setCapacity(roomTypeDetails.getCapacity());
            existing.setAmenities(roomTypeDetails.getAmenities());
            return ResponseEntity.ok(roomTypeRepository.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Видалити тип кімнати", description = "Доступно лише для ADMIN")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteRoomType(@Parameter(description = "ID типу кімнати") @PathVariable Long id) {
        if (roomTypeRepository.existsById(id)) {
            roomTypeRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}