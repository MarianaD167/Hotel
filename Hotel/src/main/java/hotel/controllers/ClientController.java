package hotel.controllers;

import hotel.entities.Client;
import hotel.repositories.ClientRepository;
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
@RequestMapping("/api/clients")
@RequiredArgsConstructor(onConstructor_ = {@Autowired})
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Clients", description = "API для управління клієнтами (лише для ADMIN)")
public class ClientController {

    private final ClientRepository clientRepository;

    @Operation(summary = "Отримати список всіх клієнтів")
    @GetMapping
    public List<Client> getAllClients() {
        return clientRepository.findAll();
    }

    @Operation(summary = "Отримати клієнта за ID")
    @GetMapping("/{id}")
    public ResponseEntity<Client> getClientById(@Parameter(description = "ID клієнта") @PathVariable Long id) {
        return clientRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Створити нового клієнта")
    @PostMapping
    public ResponseEntity<Client> createClient(@RequestBody Client client) {
        client.setId(null);
        Client savedClient = clientRepository.save(client);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedClient);
    }

    @Operation(summary = "Оновити дані клієнта")
    @PutMapping("/{id}")
    public ResponseEntity<Client> updateClient(@Parameter(description = "ID клієнта") @PathVariable Long id, @RequestBody Client clientDetails) {
        return clientRepository.findById(id).map(existingClient -> {
            existingClient.setFullName(clientDetails.getFullName());
            existingClient.setPassportData(clientDetails.getPassportData());
            existingClient.setPhone(clientDetails.getPhone());
            existingClient.setEmail(clientDetails.getEmail());
            existingClient.setDob(clientDetails.getDob());
            return ResponseEntity.ok(clientRepository.save(existingClient));
        }).orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Видалити клієнта")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteClient(@Parameter(description = "ID клієнта") @PathVariable Long id) {
        if (clientRepository.existsById(id)) {
            clientRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}