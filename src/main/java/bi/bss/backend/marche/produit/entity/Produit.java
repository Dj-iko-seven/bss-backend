package bi.bss.backend.marche.produit.entity;

import bi.bss.backend.marche.categorie.entity.CategorieProduit;
import bi.bss.backend.securite.entity.Utilisateur;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "produits")
@Getter
@Setter
@NoArgsConstructor
public class Produit {

    public enum StatutProduit {
        BROUILLON, EN_ATTENTE_VALIDATION, PUBLIE, REFUSE, SUSPENDU, ARCHIVE, MASQUE, SUPPRIME
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference_publique", nullable = false, unique = true)
    private UUID referencePublique = UUID.randomUUID();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "vendeur_utilisateur_id", nullable = false)
    private Utilisateur vendeurUtilisateur;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "categorie_id")
    private CategorieProduit categorie;

    @Column(nullable = false, length = 255)
    private String nom;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal prix;

    @Column(nullable = false, length = 10)
    private String devise = "FBu";

    @Column(name = "quantite_disponible")
    private Integer quantiteDisponible;

    @Column(nullable = false)
    private Boolean disponible = true;

    @Column(name = "localisation_textuelle", length = 255)
    private String localisationTextuelle;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatutProduit statut = StatutProduit.BROUILLON;

    @Column(name = "est_supprime_logique", nullable = false)
    private Boolean estSupprimeLogique = false;

    @Column(name = "date_publication")
    private Instant datePublication;

    @CreationTimestamp
    @Column(name = "date_creation", nullable = false, updatable = false)
    private Instant dateCreation;

    @UpdateTimestamp
    @Column(name = "date_modification", nullable = false)
    private Instant dateModification;

    @Column(name = "cree_par")
    private Long creePar;

    @Column(name = "modifie_par")
    private Long modifiePar;
}
