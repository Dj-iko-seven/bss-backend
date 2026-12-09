package bi.bss.backend.opportunite.publication.entity;

import bi.bss.backend.opportunite.categorie.entity.CategorieOpportunite;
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
@Table(name = "opportunites")
@Getter
@Setter
@NoArgsConstructor
public class Opportunite {

    public enum StatutOpportunite {
        BROUILLON, PUBLIEE, EXPIREE, ARCHIVEE, SUPPRIMEE
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference_publique", nullable = false, unique = true)
    private UUID referencePublique = UUID.randomUUID();

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categorie_id")
    private CategorieOpportunite categorie;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "publie_par_utilisateur_id", nullable = false)
    private Utilisateur publiePar;

    @Column(name = "type_opportunite", nullable = false, length = 60)
    private String typeOpportunite;

    @Column(nullable = false, length = 255)
    private String titre;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "organisation_nom", length = 255)
    private String organisationNom;

    @Column(name = "localisation_textuelle", length = 255)
    private String localisationTextuelle;

    @Column(name = "date_publication")
    private Instant datePublication;

    @Column(name = "date_limite")
    private Instant dateLimite;

    @Column(nullable = false, length = 30)
    private String statut = StatutOpportunite.BROUILLON.name();

    @Column(name = "est_supprime_logique", nullable = false)
    private Boolean estSupprimeLogique = false;

    @CreationTimestamp
    @Column(name = "date_creation", nullable = false, updatable = false)
    private Instant dateCreation;

    @UpdateTimestamp
    @Column(name = "date_modification", nullable = false)
    private Instant dateModification;
}
