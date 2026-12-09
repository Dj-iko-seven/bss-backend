package bi.bss.backend.verificationentreprise.service;

import bi.bss.backend.verificationentreprise.dto.request.AttacherDocumentDemandeRequest;
import bi.bss.backend.verificationentreprise.dto.request.CreerDemandeVerificationRequest;
import bi.bss.backend.verificationentreprise.dto.request.DeciderDemandeVerificationRequest;
import bi.bss.backend.verificationentreprise.dto.response.DemandeVerificationResponse;
import bi.bss.backend.verificationentreprise.dto.response.HistoriqueDecisionResponse;

import java.util.List;

public interface VerificationEntrepriseService {
    DemandeVerificationResponse creerDemande(Long utilisateurId, CreerDemandeVerificationRequest req);

    List<DemandeVerificationResponse> mesDemandes(Long utilisateurId);

    DemandeVerificationResponse attacherDocument(Long utilisateurId, Long demandeId, AttacherDocumentDemandeRequest req);

    DemandeVerificationResponse decider(Long demandeId, Long decideurUtilisateurId, DeciderDemandeVerificationRequest req);

    List<HistoriqueDecisionResponse> historique(Long utilisateurId, Long demandeId);
}
