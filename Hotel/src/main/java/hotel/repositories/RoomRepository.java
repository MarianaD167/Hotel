package hotel.repositories;

import hotel.entities.Room;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;
import java.util.Optional;

@Repository
public interface RoomRepository extends JpaRepository<Room, Long> {

    // Пошук кімнати за її номером (унікальне поле)
    Optional<Room> findByRoomNumber(String roomNumber);

    // Отримати всі кімнати з певним статусом (наприклад, 'Available')
    List<Room> findByStatus(String status);

    // Отримати всі кімнати певного типу
    List<Room> findByRoomTypeId(Long roomTypeId);
}