package bi.bss.backend.document.controller;

import bi.bss.backend.common.dto.MessageResponse;
import bi.bss.backend.document.dto.DocumentDtos;
import bi.bss.backend.document.service.DocumentService;
import jakarta.validation.Valid;
import org.springframework.core.io.InputStreamResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "Documents", description = "Gestion des documents.")
@RestController
@RequestMapping("/api")
public class DocumentController {

    private final DocumentService documentService;

    public DocumentController(DocumentService documentService) {
        this.documentService = documentService;
    }

    @PostMapping(value = "/documents", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<DocumentDtos.DocumentReponse> deposer(
            @RequestParam("fichier") MultipartFile fichier,
            @RequestParam("typeDocumentId") Long typeDocumentId,
            @RequestParam(value = "nomOriginal", required = false) String nomOriginal) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(documentService.deposer(fichier, typeDocumentId, nomOriginal));
    }

    @GetMapping("/documents/moi")
    @PreAuthorize("isAuthenticated()")
    public List<DocumentDtos.DocumentReponse> listerMesDocuments() {
        return documentService.listerMesDocuments();
    }

    @GetMapping("/documents")
    @PreAuthorize("hasRole('SUPER_ADMINISTRATEUR') or hasAnyAuthority('DOCUMENT_GERER','UTILISATEUR_CONSULTER')")
    public List<DocumentDtos.DocumentReponse> listerParType(@RequestParam String type) {
        return documentService.listerParType(type);
    }

    @GetMapping("/documents/{id}")
    @PreAuthorize("isAuthenticated()")
    public DocumentDtos.DocumentReponse consulter(@PathVariable Long id) {
        return documentService.consulter(id);
    }

    @GetMapping("/documents/{id}/telecharger")
    @PreAuthorize("isAuthenticated()")
    public ResponseEntity<InputStreamResource> telecharger(@PathVariable Long id) {
        DocumentService.Telechargement telechargement = documentService.telecharger(id);
        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(telechargement.document().getTypeMime()))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + telechargement.document().getNomOriginal() + "\"")
                .body(new InputStreamResource(telechargement.flux()));
    }

    @DeleteMapping("/documents/{id}")
    @PreAuthorize("isAuthenticated()")
    public MessageResponse supprimer(@PathVariable Long id) {
        documentService.supprimer(id);
        return new MessageResponse("Document supprime");
    }

    @GetMapping("/public/types-documents")
    public List<DocumentDtos.TypeDocumentReponse> listerTypes() {
        return documentService.listerTypes();
    }

    @PostMapping("/types-documents")
    @PreAuthorize("hasRole('SUPER_ADMINISTRATEUR') or hasAnyAuthority('DOCUMENT_GERER','UTILISATEUR_MODIFIER')")
    public ResponseEntity<DocumentDtos.TypeDocumentReponse> creerType(
            @Valid @org.springframework.web.bind.annotation.RequestBody DocumentDtos.TypeDocumentRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(documentService.creerType(requete));
    }
}
