package hotel.controllers;

import hotel.entities.BookingService;
import hotel.repositories.BookingRepository;
import hotel.repositories.BookingServiceRepository;
import hotel.repositories.ServiceRepository;
import io.swagger.v3.oas.annotations.Operation;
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
@RequestMapping("/api/booking-services")
@RequiredArgsConstructor(onConstructor_ = {@Autowired})
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Booking Services", description = "API для додавання послуг до існуючих бронювань")
public class BookingServiceController {

    private final BookingServiceRepository bookingServiceRepository;
    private final BookingRepository bookingRepository;
    private final ServiceRepository serviceRepository;

    @Data
    public static class BookingServiceRequest {
        private Long bookingId;
        private Long serviceId;
        private Integer quantity;
    }

    @Operation(summary = "Отримати всі послуги замовлені в бронюваннях", description = "Доступно лише для ADMIN")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<BookingService> getAllBookingServices() {
        return bookingServiceRepository.findAll();
    }

    @Operation(summary = "Додати послугу до бронювання", description = "Доступно для ролей USER та ADMIN")
    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> createBookingService(@RequestBody BookingServiceRequest request) {
        var booking = bookingRepository.findById(request.getBookingId());
        var service = serviceRepository.findById(request.getServiceId());

        if (booking.isEmpty() || service.isEmpty()) {
            return ResponseEntity.badRequest().body("Бронювання або послугу не знайдено");
        }

        BookingService bs = new BookingService();
        bs.setBooking(booking.get());
        bs.setService(service.get());
        bs.setQuantity(request.getQuantity() != null ? request.getQuantity() : 1);

        BookingService savedBs = bookingServiceRepository.save(bs);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedBs);
    }
}