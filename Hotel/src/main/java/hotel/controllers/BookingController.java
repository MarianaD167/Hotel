package hotel.controllers;

import hotel.entities.Booking;
import hotel.repositories.BookingRepository;
import hotel.repositories.ClientRepository;
import hotel.repositories.RoomRepository;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@RequiredArgsConstructor(onConstructor_ = {@Autowired})
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Bookings", description = "API для управління бронюваннями")
public class BookingController {

    private final BookingRepository bookingRepository;
    private final ClientRepository clientRepository;
    private final RoomRepository roomRepository;

    @Data
    public static class BookingRequest {
        private Long clientId;
        private Long roomId;
        private LocalDate checkInDate;
        private LocalDate checkOutDate;
        private BigDecimal totalPrice;
    }

    @Operation(summary = "Отримати всі бронювання", description = "Повертає список усіх бронювань у готелі")
    @GetMapping
    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @Operation(summary = "Отримати бронювання за ID")
    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBookingById(@Parameter(description = "ID бронювання") @PathVariable Long id) {
        return bookingRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @Operation(summary = "Створити нове бронювання", description = "Доступно для ролей USER та ADMIN")
    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> createBooking(@RequestBody BookingRequest request) {
        var client = clientRepository.findById(request.getClientId());
        var room = roomRepository.findById(request.getRoomId());

        if (client.isEmpty() || room.isEmpty()) {
            return ResponseEntity.badRequest().body("Клієнта або кімнату з таким ID не знайдено");
        }

        Booking booking = new Booking();
        booking.setClient(client.get());
        booking.setRoom(room.get());
        booking.setCheckInDate(request.getCheckInDate());
        booking.setCheckOutDate(request.getCheckOutDate());
        booking.setTotalPrice(request.getTotalPrice());

        Booking savedBooking = bookingRepository.save(booking);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedBooking);
    }

    @Operation(summary = "Видалити бронювання", description = "Доступно для ролей USER та ADMIN")
    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<Void> deleteBooking(@Parameter(description = "ID бронювання") @PathVariable Long id) {
        if (bookingRepository.existsById(id)) {
            bookingRepository.deleteById(id);
            return ResponseEntity.noContent().build();
        }
        return ResponseEntity.notFound().build();
    }
}