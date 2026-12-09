package bi.bss.backend.verificationentreprise.service;

import bi.bss.backend.document.entity.Document;
import bi.bss.backend.document.repository.DocumentRepository;
import bi.bss.backend.enums.StatutVerificationEntreprise;
import bi.bss.backend.profil.entity.ProfilEntreprise;
import bi.bss.backend.profil.repository.ProfilEntrepriseRepository;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import bi.bss.backend.verificationentreprise.dto.request.AttacherDocumentDemandeRequest;
import bi.bss.backend.verificationentreprise.dto.request.CreerDemandeVerificationRequest;
import bi.bss.backend.verificationentreprise.dto.request.DeciderDemandeVerificationRequest;
import bi.bss.backend.verificationentreprise.dto.response.DemandeVerificationResponse;
import bi.bss.backend.verificationentreprise.dto.response.HistoriqueDecisionResponse;
import bi.bss.backend.verificationentreprise.entity.DemandeVerificationEntreprise;
import bi.bss.backend.verificationentreprise.entity.DocumentDemandeVerification;
import bi.bss.backend.verificationentreprise.entity.HistoriqueDecisionVerification;
import bi.bss.backend.verificationentreprise.enums.StatutDemandeVerificationEntreprise;
import bi.bss.backend.verificationentreprise.exception.DemandeVerificationIntrouvableException;
import bi.bss.backend.verificationentreprise.repository.DemandeVerificationEntrepriseRepository;
import bi.bss.backend.verificationentreprise.repository.DocumentDemandeVerificationRepository;
import bi.bss.backend.verificationentreprise.repository.HistoriqueDecisionVerificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class VerificationEntrepriseServiceImpl implements VerificationEntrepriseService {

    private final ProfilEntrepriseRepository profilEntrepriseRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final DemandeVerificationEntrepriseRepository demandeRepo;
    private final DocumentDemandeVerificationRepository docDemandeRepo;
    private final HistoriqueDecisionVerificationRepository histRepo;
    private final DocumentRepository documentRepository;

    @Override
    public DemandeVerificationResponse creerDemande(Long utilisateurId, CreerDemandeVerificationRequest req) {
        ProfilEntreprise p = profilEntrepriseRepository.findByUtilisateurId(utilisateurId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Creez d'abord votre profil entreprise"));
        Utilisateur u = utilisateurRepository.findById(utilisateurId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Utilisateur introuvable"));
        DemandeVerificationEntreprise d = new DemandeVerificationEntreprise();
        d.setProfilEntreprise(p);
        d.setStatut(StatutDemandeVerificationEntreprise.PENDING);
        d.setCreePar(u);
        DemandeVerificationEntreprise saved = demandeRepo.save(d);
        if (p.getStatutVerification() == StatutVerificationEntreprise.EN_ATTENTE) {
            p.setStatutVerification(StatutVerificationEntreprise.EN_EXAMEN);
        }
        return toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public List<DemandeVerificationResponse> mesDemandes(Long utilisateurId) {
        ProfilEntreprise p = profilEntrepriseRepository.findByUtilisateurId(utilisateurId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Profil entreprise introuvable"));
        return demandeRepo.findByProfilEntrepriseIdOrderByDateCreationDesc(p.getId()).stream()
                .map(this::toResponse)
                .toList();
    }

    @Override
    public DemandeVerificationResponse attacherDocument(Long utilisateurId, Long demandeId, AttacherDocumentDemandeRequest req) {
        DemandeVerificationEntreprise d = demandeRepo.findById(demandeId)
                .orElseThrow(() -> new DemandeVerificationIntrouvableException("Demande introuvable"));
        if (!d.getProfilEntreprise().getUtilisateur().getId().equals(utilisateurId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acces refuse");
        }
        Document doc = documentRepository.findById(req.documentId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Document introuvable"));
        DocumentDemandeVerification dd = new DocumentDemandeVerification();
        dd.setDemande(d);
        dd.setDocument(doc);
        dd.setTypePiece(req.typePiece());
        docDemandeRepo.save(dd);
        return toResponse(d);
    }

    @Override
    public DemandeVerificationResponse decider(Long demandeId, Long decideurUtilisateurId, DeciderDemandeVerificationRequest req) {
        DemandeVerificationEntreprise d = demandeRepo.findById(demandeId)
                .orElseThrow(() -> new DemandeVerificationIntrouvableException("Demande introuvable"));
        Utilisateur decideur = utilisateurRepository.findById(decideurUtilisateurId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Decideur introuvable"));

        if (d.getStatut() == StatutDemandeVerificationEntreprise.VERIFIED || d.getStatut() == StatutDemandeVerificationEntreprise.REJECTED) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "Demande deja finalisee");
        }

        HistoriqueDecisionVerification h = new HistoriqueDecisionVerification();
        h.setDemande(d);
        h.setDecideurUtilisateur(decideur);
        h.setDecision(req.decision());
        h.setMotif(req.motif());
        histRepo.save(h);

        ProfilEntreprise p = d.getProfilEntreprise();
        switch (req.decision()) {
            case APPROUVEE -> {
                d.setStatut(StatutDemandeVerificationEntreprise.VERIFIED);
                p.setStatutVerification(StatutVerificationEntreprise.VERIFIEE);
            }
            case REJETEE -> {
                d.setStatut(StatutDemandeVerificationEntreprise.REJECTED);
                d.setMotifRejet(req.motif());
                p.setStatutVerification(StatutVerificationEntreprise.REJETEE);
            }
            case SUSPENDUE -> {
                d.setStatut(StatutDemandeVerificationEntreprise.SUSPENDED);
                d.setMotifRejet(req.motif());
                p.setStatutVerification(StatutVerificationEntreprise.SUSPENDUE);
            }
            case DEMANDE_COMPLEMENTS -> {
                d.setStatut(StatutDemandeVerificationEntreprise.ADDITIONAL_INFORMATION_REQUIRED);
            }
        }
        demandeRepo.save(d);
        profilEntrepriseRepository.save(p);
        return toResponse(d);
    }

    @Override
    @Transactional(readOnly = true)
    public List<HistoriqueDecisionResponse> historique(Long utilisateurId, Long demandeId) {
        DemandeVerificationEntreprise d = demandeRepo.findById(demandeId)
                .orElseThrow(() -> new DemandeVerificationIntrouvableException("Demande introuvable"));
        if (!d.getProfilEntreprise().getUtilisateur().getId().equals(utilisateurId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acces refuse");
        }
        return histRepo.findByDemandeIdOrderByDateDecisionDesc(demandeId).stream()
                .map(h -> new HistoriqueDecisionResponse(
                        h.getId(),
                        h.getDemande().getId(),
                        h.getDecideurUtilisateur().getId(),
                        h.getDecision(),
                        h.getMotif(),
                        h.getDateDecision()
                ))
                .toList();
    }

    private DemandeVerificationResponse toResponse(DemandeVerificationEntreprise d) {
        List<Long> docIds = docDemandeRepo.findByDemandeId(d.getId()).stream()
                .map(dd -> dd.getDocument().getId())
                .toList();
        return new DemandeVerificationResponse(
                d.getId(),
                d.getProfilEntreprise().getId(),
                d.getStatut(),
                d.getMotifRejet(),
                d.getDateCreation(),
                d.getDateModification(),
                docIds
        );
    }
}
