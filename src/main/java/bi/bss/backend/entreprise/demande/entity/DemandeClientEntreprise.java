package bi.bss.backend.entreprise.demande.entity;

import bi.bss.backend.marche.produit.entity.Produit;
import bi.bss.backend.profil.entity.ProfilEntreprise;
import bi.bss.backend.securite.entity.Utilisateur;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "demandes_clients_entreprise")
@Getter
@Setter
@NoArgsConstructor
public class DemandeClientEntreprise {
    public enum Statut { NOUVELLE, EN_COURS, REPONDUE, FERMEE }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference_publique", nullable = false, unique = true)
    private UUID referencePublique = UUID.randomUUID();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "profil_entreprise_id", nullable = false)
    private ProfilEntreprise profilEntreprise;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "client_utilisateur_id", nullable = false)
    private Utilisateur client;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "produit_id")
    private Produit produit;

    @Column(name = "sujet", nullable = false, length = 255)
    private String sujet;

    @Column(name = "message", nullable = false, columnDefinition = "TEXT")
    private String message;

    @Enumerated(EnumType.STRING)
    @Column(name = "statut", nullable = false, length = 30)
    private Statut statut = Statut.NOUVELLE;

    @Column(name = "reponse_entreprise", columnDefinition = "TEXT")
    private String reponseEntreprise;

    @Column(name = "date_reponse")
    private Instant dateReponse;

    @CreationTimestamp
    @Column(name = "date_creation", nullable = false, updatable = false)
    private Instant dateCreation;

    @UpdateTimestamp
    @Column(name = "date_modification", nullable = false)
    private Instant dateModification;
}
