package hotel.repositories;

import hotel.entities.Client;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.Optional;

@Repository
public interface ClientRepository extends JpaRepository<Client, Long> {

    // Пошук клієнта за паспортними даними (унікальне поле)
    Optional<Client> findByPassportData(String passportData);

    // Перевірка, чи існує клієнт з таким телефоном
    boolean existsByPhone(String phone);
}