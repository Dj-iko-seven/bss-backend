package bi.bss.backend.appeldoffres.entity;

import bi.bss.backend.institution.entity.InstitutionPublique;
import bi.bss.backend.securite.entity.Utilisateur;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "appels_offres")
@Getter
@Setter
@NoArgsConstructor
public class AppelOffres {

    public enum StatutAppelOffres {
        BROUILLON, PUBLIE, CLOTURE, ARCHIVE, SUPPRIME
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference_publique", nullable = false, unique = true)
    private UUID referencePublique = UUID.randomUUID();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "publie_par_utilisateur_id", nullable = false)
    private Utilisateur publiePar;

    @Column(name = "est_officiel_public", nullable = false)
    private Boolean estOfficielPublic = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "institution_publique_id")
    private InstitutionPublique institutionPublique;

    @Column(nullable = false, length = 255)
    private String titre;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "organisme_nom", length = 255)
    private String organismeNom;

    @Column(name = "localisation_textuelle", length = 255)
    private String localisationTextuelle;

    @Column(name = "date_publication")
    private Instant datePublication;

    @Column(name = "date_limite")
    private Instant dateLimite;

    @Column(nullable = false, length = 30)
    private String statut = StatutAppelOffres.BROUILLON.name();

    @Column(name = "est_supprime_logique", nullable = false)
    private Boolean estSupprimeLogique = false;

    @Column(name = "est_archive", nullable = false)
    private Boolean estArchive = false;

    @CreationTimestamp
    @Column(name = "date_creation", nullable = false, updatable = false)
    private Instant dateCreation;

    @UpdateTimestamp
    @Column(name = "date_modification", nullable = false)
    private Instant dateModification;
}
