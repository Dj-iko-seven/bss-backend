package bi.bss.backend.messagerie.entity;
import bi.bss.backend.securite.entity.Utilisateur;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*; import lombok.Getter; import lombok.NoArgsConstructor; import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp; import java.time.Instant;
@Entity @Table(name="conversations") @Getter @Setter @NoArgsConstructor
public class Conversation {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @JsonIgnore @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="participant_a_id",nullable=false) private Utilisateur participantA;
 @JsonIgnore @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="participant_b_id",nullable=false) private Utilisateur participantB;
 @CreationTimestamp @Column(name="date_creation",nullable=false,updatable=false) private Instant dateCreation;
}
