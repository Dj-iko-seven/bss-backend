package bi.bss.backend.marche.moderation.entity;

import bi.bss.backend.marche.produit.entity.Produit;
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

import java.time.Instant;

@Entity
@Table(name = "decisions_moderation_produits")
@Getter
@Setter
@NoArgsConstructor
public class DecisionModerationProduit {

    public enum DecisionModeration {
        APPROUVER, REFUSER, SUSPENDRE, REJETER_SIGNALEMENT, MASQUER, SUPPRIMER_LOGIQUEMENT
    }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "produit_id", nullable = false)
    private Produit produit;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "moderateur_utilisateur_id", nullable = false)
    private Utilisateur moderateur;

    @Column(nullable = false, length = 30)
    private String decision;

    @Column(columnDefinition = "TEXT")
    private String motif;

    @CreationTimestamp
    @Column(name = "date_decision", nullable = false, updatable = false)
    private Instant dateDecision;
}
