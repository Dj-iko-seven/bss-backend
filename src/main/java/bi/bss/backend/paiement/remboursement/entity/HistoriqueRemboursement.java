package bi.bss.backend.paiement.remboursement.entity;
import bi.bss.backend.securite.entity.Utilisateur; import jakarta.persistence.*; import lombok.Getter; import lombok.NoArgsConstructor; import lombok.Setter; import org.hibernate.annotations.CreationTimestamp; import java.time.Instant;
@Entity @Table(name="historique_remboursements") @Getter @Setter @NoArgsConstructor
public class HistoriqueRemboursement {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="remboursement_id",nullable=false) private Remboursement remboursement;
 @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="acteur_utilisateur_id") private Utilisateur acteur;
 @Column(nullable=false,length=60) private String action; @Column(name="ancien_statut",length=40) private String ancienStatut;
 @Column(name="nouveau_statut",nullable=false,length=40) private String nouveauStatut; @Column(columnDefinition="TEXT") private String commentaire;
 @CreationTimestamp @Column(name="date_creation",nullable=false,updatable=false) private Instant dateCreation;
}
