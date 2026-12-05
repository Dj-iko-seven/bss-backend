package bi.bss.backend.notification.repository;

import bi.bss.backend.notification.entity.EnvoiNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface EnvoiNotificationRepository extends JpaRepository<EnvoiNotification, Long> {

    List<EnvoiNotification> findByNotificationId(Long notificationId);
}
