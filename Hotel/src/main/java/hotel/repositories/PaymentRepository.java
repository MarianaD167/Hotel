package hotel.repositories;

import hotel.entities.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface PaymentRepository extends JpaRepository<Payment, Long> {

    // Отримати всі платежі за певним бронюванням
    List<Payment> findByBookingId(Long bookingId);
}