package bi.bss.backend.notification.dto;

import bi.bss.backend.enums.CanalNotification;
import bi.bss.backend.enums.StatutNotification;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;

public final class NotificationDtos {

    private NotificationDtos() {
    }

    public record NotificationReponse(
            Long id,
            String type,
            String titre,
            String message,
            CanalNotification canal,
            StatutNotification statut,
            Instant dateCreation,
            Instant dateEnvoi,
            Instant dateLecture
    ) {
    }

    public record CompteurReponse(long nonLues) {
    }

    public record PreferenceReponse(
            Long id,
            String typeNotification,
            CanalNotification canal,
            Boolean estActif
    ) {
    }

    public record PreferenceRequete(
            @NotBlank String typeNotification,
            @NotNull CanalNotification canal,
            @NotNull Boolean estActif
    ) {
    }
}
