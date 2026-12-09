package bi.bss.backend.verificationentreprise.entity;

import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.verificationentreprise.enums.DecisionDemandeVerificationFinale;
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

import java.time.Instant;

@Entity
@Table(name = "historiques_decisions_verification_entreprise")
@Getter
@Setter
@NoArgsConstructor
public class HistoriqueDecisionVerification {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "demande_id", nullable = false)
    private DemandeVerificationEntreprise demande;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "decideur_utilisateur_id", nullable = false)
    private Utilisateur decideurUtilisateur;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private DecisionDemandeVerificationFinale decision;

    @Column(columnDefinition = "TEXT")
    private String motif;

    @CreationTimestamp
    @Column(name = "date_decision", nullable = false, updatable = false)
    private Instant dateDecision;
}
