package bi.bss.backend.service.controller;

import bi.bss.backend.common.dto.MessageResponse;
import bi.bss.backend.enums.StatutProcedure;
import bi.bss.backend.service.dto.ServicePublicDtos;
import bi.bss.backend.service.service.ProcedureService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api")
@Tag(name = "Procedures", description = "Gestion et consultation des procedures des services publics.")
public class ProcedureController {

    private static final String GESTION =
            "hasRole('SUPER_ADMINISTRATEUR') or hasAnyAuthority('PROCEDURE_GERER','SERVICE_PUBLIC_MODIFIER','INSTITUTION_GERER','UTILISATEUR_MODIFIER')";

    private final ProcedureService procedureService;

    public ProcedureController(ProcedureService procedureService) {
        this.procedureService = procedureService;
    }

    @Operation(summary = "Lister les procedures publiees d'un service (public)")
    @GetMapping("/public/services/{serviceId}/procedures")
    public List<ServicePublicDtos.ProcedureReponse> listerPubliees(@PathVariable Long serviceId) {
        return procedureService.listerPublieesParService(serviceId);
    }

    @Operation(summary = "Lister les procedures publiees (public)")
    @GetMapping("/public/procedures")
    public List<ServicePublicDtos.ProcedureReponse> listerPubliques() {
        return procedureService.listerPubliees();
    }

    @Operation(summary = "Detail d'une procedure (public)")
    @GetMapping("/public/procedures/{id}")
    public ServicePublicDtos.ProcedureDetailReponse detailPublic(@PathVariable Long id) {
        return procedureService.detail(id);
    }

    @Operation(summary = "Lister toutes les procedures (gestion)")
    @GetMapping("/procedures")
    @PreAuthorize(GESTION)
    public List<ServicePublicDtos.ProcedureReponse> lister() {
        return procedureService.lister();
    }

    @GetMapping("/services/{serviceId}/procedures")
    @PreAuthorize(GESTION)
    public List<ServicePublicDtos.ProcedureReponse> lister(@PathVariable Long serviceId) {
        return procedureService.listerParService(serviceId);
    }

    @Operation(summary = "Creer une procedure pour un service (gestion)")
    @PostMapping("/services/{serviceId}/procedures")
    @PreAuthorize(GESTION)
    public ResponseEntity<ServicePublicDtos.ProcedureReponse> creer(
            @PathVariable Long serviceId,
            @Valid @RequestBody ServicePublicDtos.ProcedureRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(procedureService.creer(serviceId, requete));
    }

    @Operation(summary = "Creer une procedure (gestion)", description = "serviceId fourni dans le corps de la requete.")
    @PostMapping("/procedures")
    @PreAuthorize(GESTION)
    public ResponseEntity<ServicePublicDtos.ProcedureReponse> creer(@Valid @RequestBody ServicePublicDtos.ProcedureCreationRequete requete) {
        ServicePublicDtos.ProcedureRequete details = new ServicePublicDtos.ProcedureRequete(
                requete.titre(), requete.description(), requete.delaiTraitement(), requete.cout(), requete.devise());
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(procedureService.creer(requete.serviceId(), details));
    }

    @GetMapping("/procedures/{id}")
    @PreAuthorize(GESTION)
    public ServicePublicDtos.ProcedureDetailReponse detail(@PathVariable Long id) {
        return procedureService.detail(id);
    }

    @PutMapping("/procedures/{id}")
    @PreAuthorize(GESTION)
    public ServicePublicDtos.ProcedureReponse modifier(
            @PathVariable Long id, @Valid @RequestBody ServicePublicDtos.ProcedureRequete requete) {
        return procedureService.modifier(id, requete);
    }

    @PatchMapping("/procedures/{id}/statut")
    @PreAuthorize(GESTION)
    public ServicePublicDtos.ProcedureReponse changerStatut(@PathVariable Long id,
                                                            @RequestParam StatutProcedure statut) {
        return procedureService.changerStatut(id, statut);
    }

    @DeleteMapping("/procedures/{id}")
    @PreAuthorize(GESTION)
    public MessageResponse supprimer(@PathVariable Long id) {
        procedureService.supprimer(id);
        return new MessageResponse("Procedure supprimee");
    }

    @GetMapping("/procedures/{id}/etapes")
    @PreAuthorize(GESTION)
    public List<ServicePublicDtos.EtapeReponse> listerEtapes(@PathVariable Long id) {
        return procedureService.listerEtapes(id);
    }

    @PostMapping("/procedures/{id}/etapes")
    @PreAuthorize(GESTION)
    public ResponseEntity<ServicePublicDtos.EtapeReponse> ajouterEtape(
            @PathVariable Long id, @Valid @RequestBody ServicePublicDtos.EtapeRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(procedureService.ajouterEtape(id, requete));
    }

    @PutMapping("/etapes/{id}")
    @PreAuthorize(GESTION)
    public ServicePublicDtos.EtapeReponse modifierEtape(
            @PathVariable Long id, @Valid @RequestBody ServicePublicDtos.EtapeRequete requete) {
        return procedureService.modifierEtape(id, requete);
    }

    @DeleteMapping("/etapes/{id}")
    @PreAuthorize(GESTION)
    public MessageResponse supprimerEtape(@PathVariable Long id) {
        procedureService.supprimerEtape(id);
        return new MessageResponse("Etape supprimee");
    }

    @GetMapping("/procedures/{id}/exigences")
    @PreAuthorize(GESTION)
    public List<ServicePublicDtos.ExigenceReponse> listerExigences(@PathVariable Long id) {
        return procedureService.listerExigences(id);
    }

    @PostMapping("/procedures/{id}/exigences")
    @PreAuthorize(GESTION)
    public ResponseEntity<ServicePublicDtos.ExigenceReponse> ajouterExigence(
            @PathVariable Long id, @Valid @RequestBody ServicePublicDtos.ExigenceRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(procedureService.ajouterExigence(id, requete));
    }

    @PutMapping("/exigences/{id}")
    @PreAuthorize(GESTION)
    public ServicePublicDtos.ExigenceReponse modifierExigence(
            @PathVariable Long id, @Valid @RequestBody ServicePublicDtos.ExigenceRequete requete) {
        return procedureService.modifierExigence(id, requete);
    }

    @DeleteMapping("/exigences/{id}")
    @PreAuthorize(GESTION)
    public MessageResponse supprimerExigence(@PathVariable Long id) {
        procedureService.supprimerExigence(id);
        return new MessageResponse("Exigence supprimee");
    }

    @GetMapping("/procedures/{id}/documents")
    @PreAuthorize(GESTION)
    public List<ServicePublicDtos.DocumentServiceReponse> listerDocuments(@PathVariable Long id) {
        return procedureService.listerDocuments(id);
    }

    @PostMapping("/procedures/{id}/documents")
    @PreAuthorize(GESTION)
    public ResponseEntity<ServicePublicDtos.DocumentServiceReponse> ajouterDocument(
            @PathVariable Long id, @Valid @RequestBody ServicePublicDtos.DocumentServiceRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(procedureService.ajouterDocument(id, requete));
    }

    @DeleteMapping("/documents-procedures/{id}")
    @PreAuthorize(GESTION)
    public MessageResponse supprimerDocument(@PathVariable Long id) {
        procedureService.supprimerDocument(id);
        return new MessageResponse("Document de procedure supprime");
    }
}
