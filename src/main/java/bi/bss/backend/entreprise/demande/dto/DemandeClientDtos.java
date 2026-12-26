package bi.bss.backend.entreprise.demande.dto;

import bi.bss.backend.entreprise.demande.entity.DemandeClientEntreprise;
import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.util.UUID;

public final class DemandeClientDtos {
    private DemandeClientDtos() {}

    public record CreerRequete(Long produitId, @NotBlank String sujet, @NotBlank String message) {}
    public record ReponseRequete(DemandeClientEntreprise.Statut statut, String reponse) {}
    public record DemandeReponse(Long id, UUID referencePublique, Long entrepriseId, String entrepriseNom,
                                 Long clientId, Long produitId, String produitNom, String sujet, String message,
                                 DemandeClientEntreprise.Statut statut, String reponseEntreprise,
                                 Instant dateCreation, Instant dateReponse) {}
    public record TableauDeBordReponse(Long totalProduits, Long produitsPublies, Long produitsEnAttente,
                                       Long demandesClients, Long demandesClientsNouvelles,
                                       Long paiementsReussis, java.math.BigDecimal montantPaye,
                                       Instant abonnementActifJusqua) {}
    public record RecommandationReponse(String type, Long id, String titre, String resume,
                                        java.math.BigDecimal score, String explication, Instant dateLimite) {}
}
