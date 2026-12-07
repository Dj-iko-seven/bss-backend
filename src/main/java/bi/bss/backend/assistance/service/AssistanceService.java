package bi.bss.backend.assistance.service;

import bi.bss.backend.assistance.dto.AssistanceDtos;
import bi.bss.backend.assistance.entity.DemandeAssistance;
import bi.bss.backend.assistance.entity.HistoriqueStatutAssistance;
import bi.bss.backend.assistance.entity.MessageAssistance;
import bi.bss.backend.assistance.entity.PieceJointeAssistance;
import bi.bss.backend.assistance.repository.DemandeAssistanceRepository;
import bi.bss.backend.assistance.repository.HistoriqueStatutAssistanceRepository;
import bi.bss.backend.assistance.repository.MessageAssistanceRepository;
import bi.bss.backend.assistance.repository.PieceJointeAssistanceRepository;
import bi.bss.backend.audit.service.AuditService;
import bi.bss.backend.common.exception.AccesRefuseException;
import bi.bss.backend.common.exception.ConflitException;
import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.document.entity.Document;
import bi.bss.backend.document.repository.DocumentRepository;
import bi.bss.backend.enums.StatutAssistance;
import bi.bss.backend.institution.entity.InstitutionPublique;
import bi.bss.backend.institution.repository.InstitutionPubliqueRepository;
import bi.bss.backend.notification.service.NotificationService;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import bi.bss.backend.securite.security.SecuriteUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
public class AssistanceService {

    private static final SecureRandom ALEATOIRE = new SecureRandom();
    private static final DateTimeFormatter FORMAT_REFERENCE = DateTimeFormatter.ofPattern("yyyyMMddHHmmss")
            .withZone(ZoneOffset.UTC);

    private final DemandeAssistanceRepository demandeRepository;
    private final MessageAssistanceRepository messageRepository;
    private final PieceJointeAssistanceRepository pieceJointeRepository;
    private final HistoriqueStatutAssistanceRepository historiqueRepository;
    private final InstitutionPubliqueRepository institutionRepository;
    private final DocumentRepository documentRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final NotificationService notificationService;
    private final AuditService auditService;

    public AssistanceService(DemandeAssistanceRepository demandeRepository,
                             MessageAssistanceRepository messageRepository,
                             PieceJointeAssistanceRepository pieceJointeRepository,
                             HistoriqueStatutAssistanceRepository historiqueRepository,
                             InstitutionPubliqueRepository institutionRepository,
                             DocumentRepository documentRepository,
                             UtilisateurRepository utilisateurRepository,
                             NotificationService notificationService,
                             AuditService auditService) {
        this.demandeRepository = demandeRepository;
        this.messageRepository = messageRepository;
        this.pieceJointeRepository = pieceJointeRepository;
        this.historiqueRepository = historiqueRepository;
        this.institutionRepository = institutionRepository;
        this.documentRepository = documentRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.notificationService = notificationService;
        this.auditService = auditService;
    }

    @Transactional
    public AssistanceDtos.DemandeReponse creer(AssistanceDtos.DemandeRequete requete) {
        Utilisateur utilisateur = utilisateurCourant();
        DemandeAssistance demande = new DemandeAssistance();
        demande.setReference(genererReference());
        demande.setUtilisateur(utilisateur);
        demande.setInstitution(requete.institutionId() == null ? null
                : institutionRepository.findById(requete.institutionId())
                .orElseThrow(() -> new RessourceNotFoundException("Institution publique", requete.institutionId())));
        demande.setTypeDemande(requete.typeDemande());
        demande.setTitre(requete.titre());
        demande.setDescription(requete.description());
        demande.setStatut(StatutAssistance.NOUVELLE);
        demande.setCreePar(utilisateur.getId());
        demande = demandeRepository.save(demande);
        enregistrerHistorique(demande, null, StatutAssistance.NOUVELLE, utilisateur);
        auditService.auditer(utilisateur, "CREATION_DEMANDE_ASSISTANCE", "demande_assistance", demande.getId());
        return mapperDemande(demande);
    }

    @Transactional(readOnly = true)
    public List<AssistanceDtos.DemandeReponse> listerMesDemandes() {
        return demandeRepository.findByUtilisateurId(SecuriteUtils.utilisateurId()).stream()
                .filter(demande -> !Boolean.TRUE.equals(demande.getEstSupprime()))
                .map(this::mapperDemande)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AssistanceDtos.DemandeReponse> listerDemandes(StatutAssistance statut, Long institutionId) {
        List<DemandeAssistance> demandes;
        if (institutionId != null) {
            demandes = demandeRepository.findByInstitutionId(institutionId);
        } else if (statut != null) {
            demandes = demandeRepository.findByStatut(statut);
        } else {
            demandes = demandeRepository.findAll();
        }
        return demandes.stream()
                .filter(demande -> !Boolean.TRUE.equals(demande.getEstSupprime()))
                .filter(demande -> statut == null || demande.getStatut() == statut)
                .map(this::mapperDemande)
                .toList();
    }

    @Transactional(readOnly = true)
    public AssistanceDtos.DetailDemandeReponse detailMoi(Long id) {
        DemandeAssistance demande = charger(id);
        verifierProprietaire(demande);
        return construireDetail(demande, true);
    }

    @Transactional(readOnly = true)
    public AssistanceDtos.DetailDemandeReponse detailAdmin(Long id) {
        return construireDetail(charger(id), false);
    }

    @Transactional
    public AssistanceDtos.MessageReponse ajouterMessageMoi(Long demandeId,
                                                           AssistanceDtos.MessageRequete requete) {
        DemandeAssistance demande = charger(demandeId);
        verifierProprietaire(demande);
        return creerMessage(demande, requete, false);
    }

    @Transactional
    public AssistanceDtos.MessageReponse ajouterMessageAdmin(Long demandeId,
                                                             AssistanceDtos.MessageRequete requete) {
        DemandeAssistance demande = charger(demandeId);
        AssistanceDtos.MessageReponse message = creerMessage(demande, requete,
                Boolean.TRUE.equals(requete.estInterne()));
        if (!Boolean.TRUE.equals(requete.estInterne())) {
            notificationService.envoyer(demande.getUtilisateur(), "ASSISTANCE",
                    "Nouveau message sur votre demande " + demande.getReference(),
                    "Un agent a repondu a votre demande d'assistance.");
        }
        return message;
    }

    @Transactional(readOnly = true)
    public List<AssistanceDtos.MessageReponse> listerMessagesMoi(Long demandeId) {
        DemandeAssistance demande = charger(demandeId);
        verifierProprietaire(demande);
        return messageRepository.findByDemandeId(demandeId).stream()
                .filter(message -> !Boolean.TRUE.equals(message.getEstInterne()))
                .map(this::mapperMessage)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<AssistanceDtos.MessageReponse> listerMessagesAdmin(Long demandeId) {
        charger(demandeId);
        return messageRepository.findByDemandeId(demandeId).stream().map(this::mapperMessage).toList();
    }

    @Transactional
    public AssistanceDtos.PieceJointeReponse ajouterPieceJointe(Long demandeId,
                                                                 AssistanceDtos.PieceJointeRequete requete) {
        DemandeAssistance demande = charger(demandeId);
        verifierProprietaireOuAdmin(demande);
        if (requete.messageId() != null) {
            MessageAssistance message = messageRepository.findById(requete.messageId())
                    .filter(m -> m.getDemande().getId().equals(demandeId))
                    .orElseThrow(() -> new RessourceNotFoundException("Message", requete.messageId()));
            if (!message.getDemande().getId().equals(demandeId)) {
                throw new ConflitException("Le message n'appartient pas a cette demande");
            }
        }
        PieceJointeAssistance pieceJointe = new PieceJointeAssistance();
        pieceJointe.setDemande(demande);
        pieceJointe.setMessage(requete.messageId() == null ? null
                : messageRepository.getReferenceById(requete.messageId()));
        pieceJointe.setDocument(chargerDocument(requete.documentId()));
        return mapperPieceJointe(pieceJointeRepository.save(pieceJointe));
    }

    @Transactional(readOnly = true)
    public List<AssistanceDtos.PieceJointeReponse> listerPiecesJointes(Long demandeId) {
        charger(demandeId);
        return pieceJointeRepository.findByDemandeId(demandeId).stream()
                .map(this::mapperPieceJointe)
                .toList();
    }

    @Transactional
    public AssistanceDtos.DemandeReponse changerStatut(Long demandeId,
                                                       AssistanceDtos.ChangementStatutRequete requete) {
        DemandeAssistance demande = charger(demandeId);
        StatutAssistance ancien = demande.getStatut();
        Utilisateur utilisateur = utilisateurCourant();
        demande.setStatut(requete.statut());
        if (requete.statut() == StatutAssistance.RESOLUE || requete.statut() == StatutAssistance.FERMEE) {
            demande.setDateCloture(Instant.now());
        }
        demande.setModifiePar(utilisateur.getId());
        demande = demandeRepository.save(demande);
        enregistrerHistorique(demande, ancien, requete.statut(), utilisateur);
        notificationService.envoyer(demande.getUtilisateur(), "ASSISTANCE",
                "Statut de votre demande " + demande.getReference(),
                "Le statut de votre demande est desormais : " + requete.statut());
        auditService.auditer(utilisateur, "CHANGEMENT_STATUT_ASSISTANCE", "demande_assistance", demande.getId());
        return mapperDemande(demande);
    }

    @Transactional(readOnly = true)
    public List<AssistanceDtos.HistoriqueReponse> listerHistorique(Long demandeId) {
        charger(demandeId);
        return historiqueRepository.findByDemandeIdOrderByDateChangementAsc(demandeId).stream()
                .map(this::mapperHistorique)
                .toList();
    }

    @Transactional
    public void supprimerMoi(Long id) {
        DemandeAssistance demande = charger(id);
        verifierProprietaire(demande);
        supprimer(demande);
    }

    @Transactional
    public void supprimerAdmin(Long id) {
        supprimer(charger(id));
    }

    private void supprimer(DemandeAssistance demande) {
        demande.setEstSupprime(true);
        demande.setDateSuppression(Instant.now());
        demande.setSupprimePar(SecuriteUtils.utilisateurId());
        demandeRepository.save(demande);
    }

    private AssistanceDtos.MessageReponse creerMessage(DemandeAssistance demande,
                                                       AssistanceDtos.MessageRequete requete,
                                                       boolean estInterne) {
        MessageAssistance message = new MessageAssistance();
        message.setDemande(demande);
        message.setAuteurUtilisateur(utilisateurCourant());
        message.setContenu(requete.contenu());
        message.setEstInterne(estInterne);
        return mapperMessage(messageRepository.save(message));
    }

    private AssistanceDtos.DetailDemandeReponse construireDetail(DemandeAssistance demande, boolean masquerInterne) {
        List<AssistanceDtos.MessageReponse> messages = messageRepository.findByDemandeId(demande.getId()).stream()
                .filter(message -> !masquerInterne || !Boolean.TRUE.equals(message.getEstInterne()))
                .map(this::mapperMessage)
                .toList();
        return new AssistanceDtos.DetailDemandeReponse(
                mapperDemande(demande),
                messages,
                pieceJointeRepository.findByDemandeId(demande.getId()).stream()
                        .map(this::mapperPieceJointe).toList(),
                historiqueRepository.findByDemandeIdOrderByDateChangementAsc(demande.getId()).stream()
                        .map(this::mapperHistorique).toList()
        );
    }

    private void enregistrerHistorique(DemandeAssistance demande, StatutAssistance ancien,
                                       StatutAssistance nouveau, Utilisateur utilisateur) {
        HistoriqueStatutAssistance historique = new HistoriqueStatutAssistance();
        historique.setDemande(demande);
        historique.setStatutPrecedent(ancien == null ? null : ancien.name());
        historique.setStatutNouveau(nouveau);
        historique.setUtilisateur(utilisateur);
        historiqueRepository.save(historique);
    }

    private String genererReference() {
        String reference;
        do {
            reference = "ASS-" + FORMAT_REFERENCE.format(Instant.now()) + "-"
                    + String.format("%04d", ALEATOIRE.nextInt(10_000));
        } while (demandeRepository.findByReference(reference).isPresent());
        return reference;
    }

    private void verifierProprietaire(DemandeAssistance demande) {
        if (!demande.getUtilisateur().getId().equals(SecuriteUtils.utilisateurId())) {
            throw new AccesRefuseException("Cette demande ne vous appartient pas");
        }
    }

    private void verifierProprietaireOuAdmin(DemandeAssistance demande) {
        Long utilisateurId = SecuriteUtils.utilisateurId();
        boolean proprietaire = demande.getUtilisateur().getId().equals(utilisateurId);
        boolean admin = SecuriteUtils.aAuthority("PUBLIC_AGENT_VALIDER")
                || SecuriteUtils.aRole("SUPER_ADMINISTRATEUR");
        if (!proprietaire && !admin) {
            throw new AccesRefuseException("Acces refuse a cette demande");
        }
    }

    private DemandeAssistance charger(Long id) {
        return demandeRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Demande d'assistance", id));
    }

    private Document chargerDocument(Long id) {
        return documentRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Document", id));
    }

    private Utilisateur utilisateurCourant() {
        return utilisateurRepository.findById(SecuriteUtils.utilisateurId())
                .orElseThrow(() -> new RessourceNotFoundException("Utilisateur", SecuriteUtils.utilisateurId()));
    }

    private AssistanceDtos.DemandeReponse mapperDemande(DemandeAssistance demande) {
        return new AssistanceDtos.DemandeReponse(
                demande.getId(),
                demande.getReference(),
                demande.getUtilisateur().getId(),
                demande.getUtilisateur().getAdresseEmail(),
                demande.getInstitution() == null ? null : demande.getInstitution().getId(),
                demande.getInstitution() == null ? null : demande.getInstitution().getNomOfficiel(),
                demande.getTypeDemande(),
                demande.getTitre(),
                demande.getDescription(),
                demande.getStatut(),
                demande.getDateCloture(),
                demande.getDateCreation(),
                demande.getDateModification()
        );
    }

    private AssistanceDtos.MessageReponse mapperMessage(MessageAssistance message) {
        return new AssistanceDtos.MessageReponse(message.getId(), message.getDemande().getId(),
                message.getAuteurUtilisateur().getId(), message.getAuteurUtilisateur().getAdresseEmail(),
                message.getContenu(), message.getEstInterne(), message.getDateCreation());
    }

    private AssistanceDtos.PieceJointeReponse mapperPieceJointe(PieceJointeAssistance pieceJointe) {
        return new AssistanceDtos.PieceJointeReponse(pieceJointe.getId(), pieceJointe.getDemande().getId(),
                pieceJointe.getMessage() == null ? null : pieceJointe.getMessage().getId(),
                pieceJointe.getDocument().getId(), pieceJointe.getDateCreation());
    }

    private AssistanceDtos.HistoriqueReponse mapperHistorique(HistoriqueStatutAssistance historique) {
        return new AssistanceDtos.HistoriqueReponse(historique.getId(), historique.getStatutPrecedent(),
                historique.getStatutNouveau(),
                historique.getUtilisateur() == null ? null : historique.getUtilisateur().getId(),
                historique.getDateChangement());
    }
}
