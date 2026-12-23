package bi.bss.backend.profilprofessionnel.entity;

import bi.bss.backend.securite.entity.Utilisateur;
import jakarta.persistence.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import lombok.Getter; import lombok.NoArgsConstructor; import lombok.Setter;
import java.time.LocalDate;

@Entity @Table(name="experiences_professionnelles") @Getter @Setter @NoArgsConstructor
public class ExperienceProfessionnelle {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @JsonIgnore @ManyToOne(fetch=FetchType.LAZY, optional=false) @JoinColumn(name="profil_professionnel_id", nullable=false) private ProfilProfessionnel profilProfessionnel;
    @Column(nullable=false) private String poste;
    @Column(nullable=false) private String organisation;
    @Column(columnDefinition="TEXT") private String description;
    @Column(name="date_debut") private LocalDate dateDebut;
    @Column(name="date_fin") private LocalDate dateFin;
    @Transient private boolean enCours;
}
