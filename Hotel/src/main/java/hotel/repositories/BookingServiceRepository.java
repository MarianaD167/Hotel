package hotel.repositories;

import hotel.entities.BookingService;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BookingServiceRepository extends JpaRepository<BookingService, Long> {

    // Отримати всі додаткові послуги для конкретного бронювання
    List<BookingService> findByBookingId(Long bookingId);
}