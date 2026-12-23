package bi.bss.backend.appeldoffres.entity;

import bi.bss.backend.securite.entity.Utilisateur;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.Instant;

@Entity
@Table(name = "soumissions_appel_offres")
@Getter @Setter @NoArgsConstructor
public class SoumissionAppelOffres {
    public enum Statut { SOUMISE, EN_EXAMEN, ACCEPTEE, REJETEE, RETIRE }
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @JsonIgnore @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "appel_offres_id", nullable = false) private AppelOffres appelOffres;
    @JsonIgnore @ManyToOne(fetch = FetchType.LAZY, optional = false) @JoinColumn(name = "soumissionnaire_utilisateur_id", nullable = false) private Utilisateur soumissionnaire;
    @Column(columnDefinition = "TEXT") private String message;
    @Column(nullable = false, length = 30) private String statut = Statut.SOUMISE.name();
    @CreationTimestamp @Column(name = "date_creation", nullable = false, updatable = false) private Instant dateCreation;
    @UpdateTimestamp @Column(name = "date_modification", nullable = false) private Instant dateModification;
}
