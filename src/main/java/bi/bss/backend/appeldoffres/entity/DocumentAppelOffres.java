package bi.bss.backend.appeldoffres.entity;
import bi.bss.backend.document.entity.Document;
import bi.bss.backend.appeldoffres.entity.AppelOffres;
import jakarta.persistence.*;
import lombok.Getter; import lombok.NoArgsConstructor; import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import java.time.Instant;
@Entity @Table(name="documents_appels_offres") @Getter @Setter @NoArgsConstructor
public class DocumentAppelOffres {
 @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
 @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="appel_offres_id", nullable=false) private AppelOffres appelOffres;
 @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="document_id", nullable=false) private Document document;
 @Column(name="libelle", length=255) private String libelle;
 @CreationTimestamp @Column(name="date_creation", nullable=false, updatable=false) private Instant dateCreation;
}
