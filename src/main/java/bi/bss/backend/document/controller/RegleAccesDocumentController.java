package bi.bss.backend.document.controller;

import bi.bss.backend.common.dto.MessageResponse;
import bi.bss.backend.document.dto.DocumentDtos;
import bi.bss.backend.document.service.RegleAccesDocumentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "Documents", description = "Regles d'acces aux documents.")
@RestController
@RequestMapping("/api/regles-acces-documents")
@PreAuthorize("hasRole('SUPER_ADMINISTRATEUR') or hasAnyAuthority('DOCUMENT_GERER','UTILISATEUR_MODIFIER')")
public class RegleAccesDocumentController {

    private final RegleAccesDocumentService regleService;

    public RegleAccesDocumentController(RegleAccesDocumentService regleService) {
        this.regleService = regleService;
    }

    @GetMapping
    public List<DocumentDtos.RegleAccesReponse> lister(
            @RequestParam(required = false) Long typeDocumentId,
            @RequestParam(required = false) Long roleId) {
        return typeDocumentId != null && roleId != null
                ? regleService.listerParTypeEtRole(typeDocumentId, roleId)
                : regleService.lister();
    }

    @PostMapping
    public ResponseEntity<DocumentDtos.RegleAccesReponse> creer(
            @Valid @RequestBody DocumentDtos.RegleAccesRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(regleService.creer(requete));
    }

    @DeleteMapping("/{id}")
    public MessageResponse supprimer(@PathVariable Long id) {
        regleService.supprimer(id);
        return new MessageResponse("Regle d'acces supprimee");
    }
}
