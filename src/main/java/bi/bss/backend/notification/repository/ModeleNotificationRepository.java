package bi.bss.backend.notification.repository;

import bi.bss.backend.notification.entity.ModeleNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ModeleNotificationRepository extends JpaRepository<ModeleNotification, Long> {

    Optional<ModeleNotification> findByCode(String code);
}
