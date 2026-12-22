package bi.bss.backend.service.controller;

import bi.bss.backend.common.dto.MessageResponse;
import bi.bss.backend.enums.StatutServicePublic;
import bi.bss.backend.service.dto.ServicePublicDtos;
import bi.bss.backend.service.service.ServicePublicService;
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

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "Services publics", description = "Gestion des services publics.")
@RestController
@RequestMapping("/api")
public class ServicePublicController {

    private static final String GESTION =
            "hasRole('SUPER_ADMINISTRATEUR') or hasAnyAuthority('SERVICE_PUBLIC_CREER','SERVICE_PUBLIC_MODIFIER','PROCEDURE_GERER','INSTITUTION_GERER','UTILISATEUR_MODIFIER')";

    private final ServicePublicService servicePublicService;

    public ServicePublicController(ServicePublicService servicePublicService) {
        this.servicePublicService = servicePublicService;
    }

    @GetMapping("/public/services")
    public List<ServicePublicDtos.ServiceReponse> listerPublies(
            @RequestParam(required = false) Long institutionId,
            @RequestParam(required = false) Long categorieId,
            @RequestParam(required = false, name = "q") String recherche) {
        return servicePublicService.listerPublies(institutionId, categorieId, recherche);
    }

    @GetMapping("/public/services/{id}")
    public ServicePublicDtos.ServiceDetailReponse detailPublic(@PathVariable Long id) {
        return servicePublicService.detailPublic(id);
    }

    @GetMapping("/public/categories-services")
    public List<ServicePublicDtos.CategorieReponse> listerCategoriesPubliques() {
        return servicePublicService.listerCategories();
    }

    @GetMapping("/services")
    @PreAuthorize(GESTION)
    public List<ServicePublicDtos.ServiceReponse> lister() {
        return servicePublicService.listerTous();
    }

    @GetMapping("/services/{id}")
    @PreAuthorize(GESTION)
    public ServicePublicDtos.ServiceDetailReponse detailAdmin(@PathVariable Long id) {
        return servicePublicService.detailAdmin(id);
    }

    @PostMapping("/services")
    @PreAuthorize(GESTION)
    public ResponseEntity<ServicePublicDtos.ServiceReponse> creer(
            @Valid @RequestBody ServicePublicDtos.ServiceRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(servicePublicService.creer(requete));
    }

    @PutMapping("/services/{id}")
    @PreAuthorize(GESTION)
    public ServicePublicDtos.ServiceReponse modifier(@PathVariable Long id,
                                                     @Valid @RequestBody ServicePublicDtos.ServiceRequete requete) {
        return servicePublicService.modifier(id, requete);
    }

    @PatchMapping("/services/{id}/statut")
    @PreAuthorize(GESTION)
    public ServicePublicDtos.ServiceReponse changerStatut(@PathVariable Long id,
                                                          @RequestParam StatutServicePublic statut) {
        return servicePublicService.changerStatut(id, statut);
    }

    @DeleteMapping("/services/{id}")
    @PreAuthorize(GESTION)
    public MessageResponse supprimer(@PathVariable Long id) {
        servicePublicService.supprimer(id);
        return new MessageResponse("Service public supprime");
    }

    @PostMapping("/categories-services")
    @PreAuthorize(GESTION)
    public ResponseEntity<ServicePublicDtos.CategorieReponse> creerCategorie(
            @Valid @RequestBody ServicePublicDtos.CategorieRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(servicePublicService.creerCategorie(requete));
    }

    @GetMapping("/services/{id}/horaires")
    @PreAuthorize(GESTION)
    public List<ServicePublicDtos.HoraireReponse> listerHoraires(@PathVariable Long id) {
        return servicePublicService.listerHoraires(id);
    }

    @PostMapping("/services/{id}/horaires")
    @PreAuthorize(GESTION)
    public ResponseEntity<ServicePublicDtos.HoraireReponse> ajouterHoraire(
            @PathVariable Long id, @Valid @RequestBody ServicePublicDtos.HoraireRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(servicePublicService.ajouterHoraire(id, requete));
    }

    @PutMapping("/horaires/{id}")
    @PreAuthorize(GESTION)
    public ServicePublicDtos.HoraireReponse modifierHoraire(
            @PathVariable Long id, @Valid @RequestBody ServicePublicDtos.HoraireRequete requete) {
        return servicePublicService.modifierHoraire(id, requete);
    }

    @DeleteMapping("/horaires/{id}")
    @PreAuthorize(GESTION)
    public MessageResponse supprimerHoraire(@PathVariable Long id) {
        servicePublicService.supprimerHoraire(id);
        return new MessageResponse("Horaire supprime");
    }

    @GetMapping("/services/{id}/contacts")
    @PreAuthorize(GESTION)
    public List<ServicePublicDtos.ContactReponse> listerContacts(@PathVariable Long id) {
        return servicePublicService.listerContacts(id);
    }

    @PostMapping("/services/{id}/contacts")
    @PreAuthorize(GESTION)
    public ResponseEntity<ServicePublicDtos.ContactReponse> ajouterContact(
            @PathVariable Long id, @Valid @RequestBody ServicePublicDtos.ContactRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(servicePublicService.ajouterContact(id, requete));
    }

    @PutMapping("/contacts/{id}")
    @PreAuthorize(GESTION)
    public ServicePublicDtos.ContactReponse modifierContact(
            @PathVariable Long id, @Valid @RequestBody ServicePublicDtos.ContactRequete requete) {
        return servicePublicService.modifierContact(id, requete);
    }

    @DeleteMapping("/contacts/{id}")
    @PreAuthorize(GESTION)
    public MessageResponse supprimerContact(@PathVariable Long id) {
        servicePublicService.supprimerContact(id);
        return new MessageResponse("Contact supprime");
    }
}
