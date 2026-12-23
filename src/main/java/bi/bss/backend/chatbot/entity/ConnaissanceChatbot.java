package bi.bss.backend.chatbot.entity;
import bi.bss.backend.institution.entity.InstitutionPublique; import bi.bss.backend.securite.entity.Utilisateur; import com.fasterxml.jackson.annotation.JsonIgnore; import jakarta.persistence.*; import lombok.Getter; import lombok.NoArgsConstructor; import lombok.Setter; import java.time.Instant; import java.time.LocalDate;
@Entity @Table(name="connaissances_chatbot") @Getter @Setter @NoArgsConstructor
public class ConnaissanceChatbot {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @Column(nullable=false) private String titre; @Column(nullable=false,columnDefinition="TEXT") private String description; private String categorie;
 @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="institution_id",nullable=false) private InstitutionPublique institution;
 @Column(name="procedure_id") private Long procedureId; @Column(nullable=false,length=10) private String langue="fr"; @Column(nullable=false,length=30) private String statut="BROUILLON";
 @Column(name="conditions_eligibilite",columnDefinition="TEXT") private String conditionsEligibilite; @Column(name="documents_requis",columnDefinition="TEXT") private String documentsRequis; @Column(columnDefinition="TEXT") private String etapes;
 @Column(name="frais_officiels",columnDefinition="TEXT") private String fraisOfficiels; @Column(name="delais_officiels",columnDefinition="TEXT") private String delaisOfficiels; private String localisation; private String contacts; @Column(name="liens_officiels",columnDefinition="TEXT") private String liensOfficiels;
 @Column(name="source_document") private String sourceDocument; @Column(name="date_publication_source") private LocalDate datePublicationSource; @Column(name="date_verification") private LocalDate dateVerification; @Column(name="prochaine_revision") private LocalDate prochaineRevision;
 @JsonIgnore @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="auteur_id",nullable=false) private Utilisateur auteur; @JsonIgnore @ManyToOne(fetch=FetchType.LAZY) @JoinColumn(name="validateur_id") private Utilisateur validateur;
 @Column(nullable=false) private Integer version=1; @Column(nullable=false) private Boolean actif=true; @Column(name="date_publication") private Instant datePublication;
 @Column(name="date_creation",insertable=false,updatable=false) private Instant dateCreation; @Column(name="date_modification",insertable=false,updatable=false) private Instant dateModification;
}
