package bi.bss.backend.messagerie.entity;
import bi.bss.backend.securite.entity.Utilisateur; import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*; import lombok.Getter; import lombok.NoArgsConstructor; import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp; import java.time.Instant;
@Entity @Table(name="messages_conversation") @Getter @Setter @NoArgsConstructor
public class MessageConversation {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @JsonIgnore @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="conversation_id",nullable=false) private Conversation conversation;
 @JsonIgnore @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="auteur_id",nullable=false) private Utilisateur auteur;
 @Column(nullable=false,columnDefinition="TEXT") private String contenu;
 @CreationTimestamp @Column(name="date_creation",nullable=false,updatable=false) private Instant dateCreation;
}
