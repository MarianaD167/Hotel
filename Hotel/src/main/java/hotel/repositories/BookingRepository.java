package hotel.repositories;

import hotel.entities.Booking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {

    // Знайти всі бронювання конкретного клієнта
    List<Booking> findByClientId(Long clientId);

    // Знайти всі бронювання для конкретної кімнати
    List<Booking> findByRoomId(Long roomId);

    // Знайти всі бронювання з певним статусом ('Confirmed', 'Completed', тощо)
    List<Booking> findByStatus(String status);
}