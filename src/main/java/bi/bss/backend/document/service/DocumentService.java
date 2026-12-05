package bi.bss.backend.document.service;

import bi.bss.backend.audit.service.AuditService;
import bi.bss.backend.common.exception.AccesRefuseException;
import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.document.dto.DocumentDtos;
import bi.bss.backend.document.entity.Document;
import bi.bss.backend.document.entity.TypeDocument;
import bi.bss.backend.document.repository.DocumentRepository;
import bi.bss.backend.document.repository.TypeDocumentRepository;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import bi.bss.backend.securite.security.SecuriteUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.io.InputStream;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;
    private final TypeDocumentRepository typeDocumentRepository;
    private final UtilisateurRepository utilisateurRepository;
    private final StockageService stockageService;
    private final AuditService auditService;

    public DocumentService(DocumentRepository documentRepository,
                           TypeDocumentRepository typeDocumentRepository,
                           UtilisateurRepository utilisateurRepository,
                           StockageService stockageService,
                           AuditService auditService) {
        this.documentRepository = documentRepository;
        this.typeDocumentRepository = typeDocumentRepository;
        this.utilisateurRepository = utilisateurRepository;
        this.stockageService = stockageService;
        this.auditService = auditService;
    }

    @Transactional
    public DocumentDtos.DocumentReponse deposer(MultipartFile fichier, Long typeDocumentId, String nomOriginal) {
        if (fichier == null || fichier.isEmpty()) {
            throw new bi.bss.backend.common.exception.RegleMetierException("Le fichier est vide");
        }
        Utilisateur proprietaire = utilisateurCourant();
        TypeDocument type = typeDocumentRepository.findById(typeDocumentId)
                .orElseThrow(() -> new RessourceNotFoundException("Type de document", typeDocumentId));

        byte[] contenu;
        try {
            contenu = fichier.getBytes();
        } catch (IOException ex) {
            throw new bi.bss.backend.common.exception.RegleMetierException("Lecture du fichier impossible");
        }

        String nom = nomOriginal != null && !nomOriginal.isBlank()
                ? nomOriginal : fichier.getOriginalFilename();
        String cle = "documents/" + proprietaire.getId() + "/" + UUID.randomUUID();
        stockageService.deposer(cle, contenu,
                fichier.getContentType() == null ? "application/octet-stream" : fichier.getContentType());

        Document document = new Document();
        document.setProprietaireUtilisateur(proprietaire);
        document.setTypeDocument(type);
        document.setNomOriginal(nom == null ? "fichier" : nom);
        document.setNomInterne(UUID.randomUUID().toString());
        document.setTypeMime(fichier.getContentType() == null ? "application/octet-stream" : fichier.getContentType());
        document.setTaille((long) contenu.length);
        document.setEmpreinteSha256(sha256(contenu));
        document.setCleStockage(cle);
        document.setCreePar(proprietaire.getId());
        document = documentRepository.save(document);
        auditService.auditer(proprietaire, "DEPOT_DOCUMENT", "document", document.getId());
        return mapper(document);
    }

    @Transactional(readOnly = true)
    public List<DocumentDtos.DocumentReponse> listerMesDocuments() {
        return documentRepository.findByProprietaireUtilisateurId(SecuriteUtils.utilisateurId()).stream()
                .filter(document -> !Boolean.TRUE.equals(document.getEstSupprime()))
                .map(this::mapper)
                .toList();
    }

    @Transactional(readOnly = true)
    public List<DocumentDtos.DocumentReponse> listerParType(String codeType) {
        return documentRepository.findByTypeDocumentCode(codeType).stream()
                .filter(document -> !Boolean.TRUE.equals(document.getEstSupprime()))
                .map(this::mapper)
                .toList();
    }

    @Transactional(readOnly = true)
    public DocumentDtos.DocumentReponse consulter(Long id) {
        return mapper(chargerAccessible(id));
    }

    @Transactional(readOnly = true)
    public Telechargement telecharger(Long id) {
        Document document = chargerAccessible(id);
        InputStream flux = stockageService.recuperer(document.getCleStockage());
        return new Telechargement(document, flux);
    }

    @Transactional
    public void supprimer(Long id) {
        Document document = chargerAccessible(id);
        document.setEstSupprime(true);
        document.setDateSuppression(Instant.now());
        document.setSupprimePar(SecuriteUtils.utilisateurId());
        documentRepository.save(document);
        try {
            stockageService.supprimer(document.getCleStockage());
        } catch (RuntimeException ignore) {
            // le document reste marque supprime meme si le stockage est indisponible
        }
    }

    @Transactional(readOnly = true)
    public List<DocumentDtos.TypeDocumentReponse> listerTypes() {
        return typeDocumentRepository.findAll().stream().map(this::mapperType).toList();
    }

    @Transactional
    public DocumentDtos.TypeDocumentReponse creerType(DocumentDtos.TypeDocumentRequete requete) {
        TypeDocument type = new TypeDocument();
        type.setCode(requete.code());
        type.setLibelle(requete.libelle());
        type.setDescription(requete.description());
        return mapperType(typeDocumentRepository.save(type));
    }

    private Document chargerAccessible(Long id) {
        Document document = documentRepository.findById(id)
                .orElseThrow(() -> new RessourceNotFoundException("Document", id));
        if (Boolean.TRUE.equals(document.getEstSupprime())) {
            throw new RessourceNotFoundException("Document", id);
        }
        boolean proprietaire = document.getProprietaireUtilisateur().getId().equals(SecuriteUtils.utilisateurId());
        boolean admin = SecuriteUtils.aRole("SUPER_ADMINISTRATEUR")
                || SecuriteUtils.aAuthority("DOCUMENT_GERER");
        if (!proprietaire && !admin) {
            throw new AccesRefuseException("Acces refuse a ce document");
        }
        return document;
    }

    private Utilisateur utilisateurCourant() {
        return utilisateurRepository.findById(SecuriteUtils.utilisateurId())
                .orElseThrow(() -> new RessourceNotFoundException("Utilisateur", SecuriteUtils.utilisateurId()));
    }

    private String sha256(byte[] contenu) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256").digest(contenu);
            StringBuilder hex = new StringBuilder(digest.length * 2);
            for (byte octet : digest) {
                hex.append(Character.forDigit((octet >> 4) & 0xF, 16));
                hex.append(Character.forDigit(octet & 0xF, 16));
            }
            return hex.toString();
        } catch (NoSuchAlgorithmException ex) {
            throw new IllegalStateException("Algorithme SHA-256 indisponible", ex);
        }
    }

    private DocumentDtos.DocumentReponse mapper(Document document) {
        return new DocumentDtos.DocumentReponse(
                document.getId(),
                document.getProprietaireUtilisateur().getId(),
                document.getTypeDocument().getId(),
                document.getTypeDocument().getCode(),
                document.getNomOriginal(),
                document.getTypeMime(),
                document.getTaille(),
                document.getEmpreinteSha256(),
                document.getStatut(),
                document.getStatutAntivirus(),
                document.getDateDepot(),
                document.getDateCreation()
        );
    }

    private DocumentDtos.TypeDocumentReponse mapperType(TypeDocument type) {
        return new DocumentDtos.TypeDocumentReponse(type.getId(), type.getCode(), type.getLibelle(),
                type.getDescription());
    }

    public record Telechargement(Document document, InputStream flux) {
    }
}
