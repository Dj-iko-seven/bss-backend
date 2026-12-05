package bi.bss.backend.notification.repository;

import bi.bss.backend.enums.StatutNotification;
import bi.bss.backend.notification.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface NotificationRepository extends JpaRepository<Notification, Long> {

    List<Notification> findByDestinataireUtilisateurIdOrderByDateCreationDesc(Long utilisateurId);

    long countByDestinataireUtilisateurIdAndStatut(Long utilisateurId, StatutNotification statut);
}
