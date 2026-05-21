package hotel.controllers;

import hotel.entities.Staff;
import hotel.repositories.StaffRepository;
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
@RequestMapping("/api/staff")
@RequiredArgsConstructor(onConstructor_ = {@Autowired})
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Staff", description = "API для управління персоналом (доступно лише для ADMIN)")
public class StaffController {

    private final StaffRepository staffRepository;

    @Operation(summary = "Отримати список всього персоналу")
    @GetMapping
    public List<Staff> getAllStaff() {
        return staffRepository.findAll();
    }

    @Operation(summary = "Отримати співробітника за ID")
    @GetMapping("/{id}")
    public ResponseEntity<Staff> getStaffById(@Parameter(description = "ID співробітника") @PathVariable Long id) {
        return staffRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Додати нового співробітника")
    @PostMapping
    public ResponseEntity<Staff> createStaff(@RequestBody Staff staff) {
        staff.setId(null);
        Staff savedStaff = staffRepository.save(staff);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedStaff);
    }

    @Operation(summary = "Оновити дані співробітника")
    @PutMapping("/{id}")
    public ResponseEntity<Staff> updateStaff(@Parameter(description = "ID співробітника") @PathVariable Long id, @RequestBody Staff staffDetails) {
        return staffRepository.findById(id).map(existing -> {
            existing.setFullName(staffDetails.getFullName());
            existing.setPosition(staffDetails.getPosition());
            existing.setSchedule(staffDetails.getSchedule());
            return ResponseEntity.ok(staffRepository.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Видалити співробітника")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStaff(@Parameter(description = "ID співробітника") @PathVariable Long id) {
        if (staffRepository.existsById(id)) {
            staffRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}