package hotel.controllers;

import hotel.entities.Service;
import hotel.repositories.ServiceRepository;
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
@RequestMapping("/api/services")
@RequiredArgsConstructor(onConstructor_ = {@Autowired})
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Services", description = "API для управління додатковими послугами готелю")
public class ServiceController {

    private final ServiceRepository serviceRepository;

    @Operation(summary = "Отримати всі послуги")
    @GetMapping
    public List<Service> getAllServices() {
        return serviceRepository.findAll();
    }

    @Operation(summary = "Отримати послугу за ID")
    @GetMapping("/{id}")
    public ResponseEntity<Service> getServiceById(@Parameter(description = "ID послуги") @PathVariable Long id) {
        return serviceRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Створити нову послугу", description = "Доступно лише для ADMIN")
    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Service> createService(@RequestBody Service service) {
        service.setId(null);
        Service savedService = serviceRepository.save(service);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedService);
    }

    @Operation(summary = "Оновити існуючу послугу", description = "Доступно лише для ADMIN")
    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Service> updateService(@Parameter(description = "ID послуги") @PathVariable Long id, @RequestBody Service serviceDetails) {
        return serviceRepository.findById(id).map(existing -> {
            existing.setServiceName(serviceDetails.getServiceName());
            existing.setPrice(serviceDetails.getPrice());
            return ResponseEntity.ok(serviceRepository.save(existing));
        }).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Видалити послугу", description = "Доступно лише для ADMIN")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> deleteService(@Parameter(description = "ID послуги") @PathVariable Long id) {
        if (serviceRepository.existsById(id)) {
            serviceRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}