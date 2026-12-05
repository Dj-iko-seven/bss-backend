package bi.bss.backend.notification.service;

import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.enums.CanalNotification;
import bi.bss.backend.enums.StatutEnvoi;
import bi.bss.backend.enums.StatutNotification;
import bi.bss.backend.notification.entity.EnvoiNotification;
import bi.bss.backend.notification.entity.HistoriqueNotification;
import bi.bss.backend.notification.entity.Notification;
import bi.bss.backend.notification.entity.PreferenceNotification;
import bi.bss.backend.notification.repository.EnvoiNotificationRepository;
import bi.bss.backend.notification.repository.HistoriqueNotificationRepository;
import bi.bss.backend.notification.repository.NotificationRepository;
import bi.bss.backend.notification.repository.PreferenceNotificationRepository;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final EnvoiNotificationRepository envoiNotificationRepository;
    private final HistoriqueNotificationRepository historiqueNotificationRepository;
    private final PreferenceNotificationRepository preferenceNotificationRepository;
    private final UtilisateurRepository utilisateurRepository;

    public NotificationService(NotificationRepository notificationRepository,
                               EnvoiNotificationRepository envoiNotificationRepository,
                               HistoriqueNotificationRepository historiqueNotificationRepository,
                               PreferenceNotificationRepository preferenceNotificationRepository,
                               UtilisateurRepository utilisateurRepository) {
        this.notificationRepository = notificationRepository;
        this.envoiNotificationRepository = envoiNotificationRepository;
        this.historiqueNotificationRepository = historiqueNotificationRepository;
        this.preferenceNotificationRepository = preferenceNotificationRepository;
        this.utilisateurRepository = utilisateurRepository;
    }

    @Transactional
    public Notification envoyer(Utilisateur destinataire, String type, String titre, String message,
                                CanalNotification canal) {
        Notification notification = new Notification();
        notification.setDestinataireUtilisateur(destinataire);
        notification.setType(type);
        notification.setTitre(titre);
        notification.setMessage(message);
        notification.setCanal(canal);
        boolean application = canal == CanalNotification.APPLICATION;
        notification.setStatut(application ? StatutNotification.ENVOYE : StatutNotification.EN_ATTENTE);
        if (application) {
            notification.setDateEnvoi(Instant.now());
        }
        notification = notificationRepository.save(notification);

        EnvoiNotification envoi = new EnvoiNotification();
        envoi.setNotification(notification);
        envoi.setCanal(canal);
        envoi.setStatut(application ? StatutEnvoi.ENVOYE : StatutEnvoi.EN_ATTENTE);
        envoi.setTentatives(application ? 1 : 0);
        if (application) {
            envoi.setDateEnvoi(Instant.now());
        }
        envoiNotificationRepository.save(envoi);

        journaliserHistorique(notification, "CREATION", "Notification creee sur le canal " + canal);
        return notification;
    }

    @Transactional
    public void envoyer(Long destinataireId, String type, String titre, String message) {
        Utilisateur destinataire = utilisateurRepository.findById(destinataireId)
                .orElseThrow(() -> new RessourceNotFoundException("Utilisateur", destinataireId));
        envoyer(destinataire, type, titre, message, CanalNotification.APPLICATION);
    }

    @Transactional
    public Notification envoyer(Utilisateur destinataire, String type, String titre, String message) {
        return envoyer(destinataire, type, titre, message, CanalNotification.APPLICATION);
    }

    @Transactional(readOnly = true)
    public List<Notification> lister(Long utilisateurId) {
        return notificationRepository.findByDestinataireUtilisateurIdOrderByDateCreationDesc(utilisateurId);
    }

    @Transactional(readOnly = true)
    public long compterNonLues(Long utilisateurId) {
        return notificationRepository.countByDestinataireUtilisateurIdAndStatut(
                utilisateurId, StatutNotification.EN_ATTENTE)
                + notificationRepository.countByDestinataireUtilisateurIdAndStatut(
                utilisateurId, StatutNotification.ENVOYE);
    }

    @Transactional
    public Notification marquerCommeLue(Long id, Long utilisateurId) {
        Notification notification = notificationRepository.findById(id)
                .filter(n -> n.getDestinataireUtilisateur().getId().equals(utilisateurId))
                .orElseThrow(() -> new RessourceNotFoundException("Notification", id));
        notification.setStatut(StatutNotification.LU);
        notification.setDateLecture(Instant.now());
        notification = notificationRepository.save(notification);
        journaliserHistorique(notification, "LECTURE", "Notification marquee comme lue");
        return notification;
    }

    @Transactional
    public PreferenceNotification definirPreference(Long utilisateurId, String typeNotification,
                                                    CanalNotification canal, boolean actif) {
        Utilisateur utilisateur = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new RessourceNotFoundException("Utilisateur", utilisateurId));
        PreferenceNotification preference = preferenceNotificationRepository
                .findByUtilisateurIdAndTypeNotificationAndCanal(utilisateurId, typeNotification, canal)
                .orElseGet(PreferenceNotification::new);
        preference.setUtilisateur(utilisateur);
        preference.setTypeNotification(typeNotification);
        preference.setCanal(canal);
        preference.setEstActif(actif);
        return preferenceNotificationRepository.save(preference);
    }

    @Transactional(readOnly = true)
    public List<PreferenceNotification> listerPreferences(Long utilisateurId) {
        return preferenceNotificationRepository.findByUtilisateurId(utilisateurId);
    }

    private void journaliserHistorique(Notification notification, String action, String detail) {
        HistoriqueNotification historique = new HistoriqueNotification();
        historique.setNotification(notification);
        historique.setAction(action);
        historique.setDetail(detail);
        historiqueNotificationRepository.save(historique);
    }
}
