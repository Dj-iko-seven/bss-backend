package bi.bss.backend.paiement.transaction.entity;

import bi.bss.backend.abonnement.souscription.entity.Souscription;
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
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "transactions_paiement")
@Getter
@Setter
@NoArgsConstructor
public class TransactionPaiement {

    public enum PrestatairePaiement {
        LUMICASH, ECOCASH, BANQUE, AUTRE
    }

    public enum StatutTransaction {
        PENDING, SUCCESS, FAILED, CANCELED, EXPIRED, PARTIALLY_REFUNDED, REFUNDED
    }

    public enum ModePaiement { STRIPE_TEST, SIMULATION }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference_interne", length = 100, unique = true)
    private String referenceInterne;

    @Column(name = "mode_paiement", nullable = false, length = 20)
    private String modePaiement = ModePaiement.SIMULATION.name();

    @Column(name = "stripe_payment_intent_id", length = 100, unique = true)
    private String stripePaymentIntentId;

    @Column(name = "stripe_session_id", length = 100, unique = true)
    private String stripeSessionId;

    @Column(name = "reference_externe", length = 255)
    private String referenceExterne;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "utilisateur_id", nullable = false)
    private Utilisateur utilisateur;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "souscription_id")
    private Souscription souscription;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal montant;

    @Column(nullable = false, length = 10)
    private String devise = "FBu";

    @Column(nullable = false, length = 30)
    private String prestataire;

    @Column(nullable = false, length = 30)
    private String statut = StatutTransaction.PENDING.name();

    @Column(name = "payload_webhook", columnDefinition = "TEXT")
    private String payloadWebhook;

    @CreationTimestamp
    @Column(name = "date_creation", nullable = false, updatable = false)
    private Instant dateCreation;

    @UpdateTimestamp
    @Column(name = "date_modification", nullable = false)
    private Instant dateModification;
}
