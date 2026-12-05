package bi.bss.backend.notification.repository;

import bi.bss.backend.notification.entity.HistoriqueNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface HistoriqueNotificationRepository extends JpaRepository<HistoriqueNotification, Long> {

    List<HistoriqueNotification> findByNotificationId(Long notificationId);
}
