package bi.bss.backend.notification.repository;

import bi.bss.backend.enums.CanalNotification;
import bi.bss.backend.notification.entity.PreferenceNotification;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PreferenceNotificationRepository extends JpaRepository<PreferenceNotification, Long> {

    List<PreferenceNotification> findByUtilisateurId(Long utilisateurId);

    Optional<PreferenceNotification> findByUtilisateurIdAndTypeNotificationAndCanal(
            Long utilisateurId, String typeNotification, CanalNotification canal);
}
