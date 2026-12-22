package bi.bss.backend.service.dto;

import bi.bss.backend.enums.JourSemaine;
import bi.bss.backend.enums.StatutCms;
import bi.bss.backend.enums.StatutInstitution;
import bi.bss.backend.enums.StatutProcedure;
import bi.bss.backend.enums.StatutServicePublic;
import bi.bss.backend.enums.TypeContact;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalTime;
import java.util.List;

public final class ServicePublicDtos {

    private ServicePublicDtos() {
    }

    public record InstitutionReponse(
            Long id,
            String nomOfficiel,
            String typeInstitution,
            String ministereRattachement,
            String adresse,
            Long provinceId,
            Long communeId,
            Long localisationId,
            String telephone,
            String adresseEmail,
            StatutInstitution statut,
            Instant dateCreation,
            Instant dateModification
    ) {
    }

    public record InstitutionRequete(
            @NotBlank String nomOfficiel,
            String typeInstitution,
            String ministereRattachement,
            String adresse,
            Long provinceId,
            Long communeId,
            Long localisationId,
            String telephone,
            String adresseEmail,
            StatutInstitution statut
    ) {
    }

    public record CategorieReponse(Long id, String code, String libelle, String description) {
    }

    public record CategorieRequete(
            @NotBlank String code,
            @NotBlank String libelle,
            String description
    ) {
    }

    public record ServiceReponse(
            Long id,
            Long institutionId,
            String institutionNom,
            Long categorieId,
            String categorieLibelle,
            String nom,
            String description,
            String conditionsAcces,
            BigDecimal cout,
            String devise,
            Long localisationId,
            String lienOfficiel,
            StatutServicePublic statut,
            Instant datePublication,
            Instant dateCreation,
            Instant dateModification
    ) {
    }

    public record ServiceRequete(
            @NotNull Long institutionId,
            Long categorieId,
            @NotBlank String nom,
            String description,
            String conditionsAcces,
            BigDecimal cout,
            String devise,
            Long localisationId,
            String lienOfficiel
    ) {
    }

    public record ChangementStatutRequete(@NotNull StatutServicePublic statut) {
    }

    public record ProcedureReponse(
            Long id,
            Long serviceId,
            String titre,
            String description,
            String delaiTraitement,
            BigDecimal cout,
            String devise,
            StatutProcedure statut,
            Instant dateCreation,
            Instant dateModification
    ) {
    }

    public record ProcedureRequete(
            @NotBlank String titre,
            String description,
            String delaiTraitement,
            BigDecimal cout,
            String devise
    ) {
    }

    public record ProcedureCreationRequete(
            @NotNull Long serviceId,
            @NotBlank String titre,
            String description,
            String delaiTraitement,
            BigDecimal cout,
            String devise
    ) {
    }

    public record EtapeReponse(Long id, Long procedureId, Integer ordreAffichage, String titre, String description) {
    }

    public record EtapeRequete(
            @NotNull Integer ordreAffichage,
            @NotBlank String titre,
            String description
    ) {
    }

    public record ExigenceReponse(Long id, Long procedureId, String libelle, String description,
                                  Boolean estObligatoire) {
    }

    public record ExigenceRequete(
            @NotBlank String libelle,
            String description,
            Boolean estObligatoire
    ) {
    }

    public record DocumentServiceReponse(Long id, Long procedureId, Long documentId, String libelle,
                                         Boolean estObligatoire) {
    }

    public record DocumentServiceRequete(
            @NotNull Long documentId,
            String libelle,
            Boolean estObligatoire
    ) {
    }

    public record HoraireReponse(Long id, Long serviceId, JourSemaine jour, LocalTime heureOuverture,
                                 LocalTime heureFermeture, Boolean estFerme) {
    }

    public record HoraireRequete(
            @NotNull JourSemaine jour,
            LocalTime heureOuverture,
            LocalTime heureFermeture,
            Boolean estFerme
    ) {
    }

    public record ContactReponse(Long id, Long serviceId, TypeContact typeContact, String valeur) {
    }

    public record ContactRequete(
            @NotNull TypeContact typeContact,
            @NotBlank String valeur
    ) {
    }

    public record ProcedureDetailReponse(
            ProcedureReponse procedure,
            List<EtapeReponse> etapes,
            List<ExigenceReponse> exigences,
            List<DocumentServiceReponse> documents
    ) {
    }

    public record ServiceDetailReponse(
            ServiceReponse service,
            List<ProcedureDetailReponse> procedures,
            List<HoraireReponse> horaires,
            List<ContactReponse> contacts
    ) {
    }

    public record InformationReponse(
            Long id,
            Long institutionId,
            String institutionNom,
            String titre,
            String contenu,
            String typeInformation,
            Instant datePublication,
            StatutCms statut,
            Long auteurUtilisateurId,
            Instant dateCreation,
            Instant dateModification
    ) {
    }

    public record InformationRequete(
            @NotNull Long institutionId,
            @NotBlank String titre,
            @NotBlank String contenu,
            String typeInformation,
            StatutCms statut
    ) {
    }
}
