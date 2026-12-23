package bi.bss.backend.paiement.remboursement.entity;

import bi.bss.backend.paiement.transaction.entity.TransactionPaiement;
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

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "remboursements")
@Getter
@Setter
@NoArgsConstructor
public class Remboursement {

    public enum Statut { DEMANDE_ENREGISTREE, EN_VERIFICATION, COMPLEMENT_REQUIS, APPROUVEE, REJETEE, EN_COURS, REMBOURSEE_PARTIELLEMENT, REMBOURSEE, ECHEC }

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "reference_publique", nullable = false, unique = true, length = 50)
    private String referencePublique = "REF-BSS-" + UUID.randomUUID();

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "transaction_id", nullable = false)
    private TransactionPaiement transaction;

    @Column(nullable = false, precision = 14, scale = 2)
    private BigDecimal montant;

    @Column(name = "montant_execute", nullable = false, precision = 14, scale = 2)
    private BigDecimal montantExecute = BigDecimal.ZERO;

    @Column(columnDefinition = "TEXT")
    private String motif;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 40)
    private String statut = Statut.DEMANDE_ENREGISTREE.name();

    @Column(name = "reference_remboursement_prestataire", length = 255)
    private String referencePrestataire;

    @UpdateTimestamp
    @Column(name = "date_modification", nullable = false)
    private Instant dateModification;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "effectue_par")
    private Utilisateur effectuePar;

    @CreationTimestamp
    @Column(name = "date_creation", nullable = false, updatable = false)
    private Instant dateCreation;
}
