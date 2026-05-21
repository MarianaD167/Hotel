package hotel.controllers;

import hotel.entities.Payment;
import hotel.repositories.BookingRepository;
import hotel.repositories.PaymentRepository;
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

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/payments")
@RequiredArgsConstructor(onConstructor_ = {@Autowired})
@SecurityRequirement(name = "bearerAuth")
@Tag(name = "Payments", description = "API для управління платежами")
public class PaymentController {

    private final PaymentRepository paymentRepository;
    private final BookingRepository bookingRepository;

    @Data
    public static class PaymentRequest {
        private Long bookingId;
        private BigDecimal amount;
        private String paymentMethod;
    }

    @Operation(summary = "Отримати всі платежі", description = "Доступно лише для ADMIN")
    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public List<Payment> getAllPayments() {
        return paymentRepository.findAll();
    }

    @Operation(summary = "Створити новий платіж", description = "Доступно для ролей USER та ADMIN")
    @PostMapping
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    public ResponseEntity<?> createPayment(@RequestBody PaymentRequest request) {
        var booking = bookingRepository.findById(request.getBookingId());

        if (booking.isEmpty()) {
            return ResponseEntity.badRequest().body("Бронювання з таким ID не знайдено");
        }

        Payment payment = new Payment();
        payment.setBooking(booking.get());
        payment.setAmount(request.getAmount());
        payment.setPaymentMethod(request.getPaymentMethod());

        Payment savedPayment = paymentRepository.save(payment);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedPayment);
    }
}