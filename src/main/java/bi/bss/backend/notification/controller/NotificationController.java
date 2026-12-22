package bi.bss.backend.notification.controller;

import bi.bss.backend.notification.dto.NotificationDtos;
import bi.bss.backend.notification.entity.Notification;
import bi.bss.backend.notification.entity.PreferenceNotification;
import bi.bss.backend.notification.service.NotificationService;
import bi.bss.backend.securite.security.SecuriteUtils;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "Notifications", description = "Notifications utilisateur.")
@RestController
@RequestMapping("/api/notifications")
@PreAuthorize("isAuthenticated()")
public class NotificationController {

    private final NotificationService notificationService;

    public NotificationController(NotificationService notificationService) {
        this.notificationService = notificationService;
    }

    @GetMapping
    public List<NotificationDtos.NotificationReponse> lister() {
        return notificationService.lister(SecuriteUtils.utilisateurId()).stream()
                .map(this::mapper)
                .toList();
    }

    @GetMapping("/non-lues/compteur")
    public NotificationDtos.CompteurReponse compterNonLues() {
        return new NotificationDtos.CompteurReponse(
                notificationService.compterNonLues(SecuriteUtils.utilisateurId()));
    }

    @PatchMapping("/{id}/lue")
    public NotificationDtos.NotificationReponse marquerCommeLue(@PathVariable Long id) {
        return mapper(notificationService.marquerCommeLue(id, SecuriteUtils.utilisateurId()));
    }

    @GetMapping("/preferences")
    public List<NotificationDtos.PreferenceReponse> listerPreferences() {
        return notificationService.listerPreferences(SecuriteUtils.utilisateurId()).stream()
                .map(this::mapperPreference)
                .toList();
    }

    @PutMapping("/preferences")
    public NotificationDtos.PreferenceReponse definirPreference(
            @Valid @RequestBody NotificationDtos.PreferenceRequete requete) {
        PreferenceNotification preference = notificationService.definirPreference(
                SecuriteUtils.utilisateurId(), requete.typeNotification(), requete.canal(),
                requete.estActif());
        return mapperPreference(preference);
    }

    private NotificationDtos.NotificationReponse mapper(Notification notification) {
        return new NotificationDtos.NotificationReponse(notification.getId(), notification.getType(),
                notification.getTitre(), notification.getMessage(), notification.getCanal(),
                notification.getStatut(), notification.getDateCreation(), notification.getDateEnvoi(),
                notification.getDateLecture());
    }

    private NotificationDtos.PreferenceReponse mapperPreference(PreferenceNotification preference) {
        return new NotificationDtos.PreferenceReponse(preference.getId(), preference.getTypeNotification(),
                preference.getCanal(), preference.getEstActif());
    }
}
