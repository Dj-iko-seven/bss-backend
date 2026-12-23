package bi.bss.backend.profilprofessionnel.controller;

import bi.bss.backend.profilprofessionnel.entity.ExperienceProfessionnelle;
import bi.bss.backend.profilprofessionnel.entity.FormationProfessionnelle;
import bi.bss.backend.profilprofessionnel.repository.ExperienceProfessionnelleRepository;
import bi.bss.backend.profilprofessionnel.repository.FormationProfessionnelleRepository;
import bi.bss.backend.profilprofessionnel.repository.ProfilProfessionnelRepository;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import bi.bss.backend.securite.security.UtilisateurPrincipal;
import jakarta.validation.Valid; import jakarta.validation.constraints.NotBlank; import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor; import org.springframework.http.HttpStatus; import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal; import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException; import java.time.LocalDate; import java.util.List;

@RestController @RequestMapping("/api/profils-professionnels/moi") @RequiredArgsConstructor
@PreAuthorize("hasAnyRole('CITOYEN','ENTREPRISE')")
public class ExperienceFormationController {
    private final ExperienceProfessionnelleRepository experiences;
    private final FormationProfessionnelleRepository formations;
    private final UtilisateurRepository utilisateurs;
    private final ProfilProfessionnelRepository profils;
    public record ExperienceRequest(@NotBlank String poste, @NotBlank String organisation, String description,
                                    @NotNull LocalDate dateDebut, LocalDate dateFin, boolean enCours) {}
    public record FormationRequest(@NotBlank String intitule, @NotBlank String etablissement, String description,
                                   LocalDate dateDebut, LocalDate dateFin) {}

    @GetMapping("/experiences") public List<ExperienceProfessionnelle> listerExperiences(@AuthenticationPrincipal UtilisateurPrincipal p) { return experiences.findByProfilProfessionnelUtilisateurIdOrderByDateDebutDesc(p.getId()); }
    @PostMapping("/experiences") @ResponseStatus(HttpStatus.CREATED)
    public ExperienceProfessionnelle creerExperience(@AuthenticationPrincipal UtilisateurPrincipal p, @Valid @RequestBody ExperienceRequest r) {
        if (r.dateFin()!=null && r.dateFin().isBefore(r.dateDebut())) throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Dates invalides");
        var e=new ExperienceProfessionnelle(); e.setProfilProfessionnel(profil(p.getId())); appliquer(e,r); return experiences.save(e);
    }
    @PutMapping("/experiences/{id}") public ExperienceProfessionnelle modifierExperience(@AuthenticationPrincipal UtilisateurPrincipal p,@PathVariable Long id,@Valid @RequestBody ExperienceRequest r) {
        var e=experiences.findByIdAndProfilProfessionnelUtilisateurId(id,p.getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Experience introuvable"));
        if(r.dateFin()!=null&&r.dateFin().isBefore(r.dateDebut()))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Dates invalides"); appliquer(e,r); return experiences.save(e);
    }
    @DeleteMapping("/experiences/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void supprimerExperience(@AuthenticationPrincipal UtilisateurPrincipal p,@PathVariable Long id) {
        experiences.delete(experiences.findByIdAndProfilProfessionnelUtilisateurId(id,p.getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Experience introuvable")));
    }
    @GetMapping("/formations") public List<FormationProfessionnelle> listerFormations(@AuthenticationPrincipal UtilisateurPrincipal p) { return formations.findByProfilProfessionnelUtilisateurIdOrderByDateDebutDesc(p.getId()); }
    @PostMapping("/formations") @ResponseStatus(HttpStatus.CREATED) public FormationProfessionnelle creerFormation(@AuthenticationPrincipal UtilisateurPrincipal p,@Valid @RequestBody FormationRequest r) {
        verifierDates(r.dateDebut(),r.dateFin()); var f=new FormationProfessionnelle(); f.setProfilProfessionnel(profil(p.getId())); appliquer(f,r); return formations.save(f);
    }
    @PutMapping("/formations/{id}") public FormationProfessionnelle modifierFormation(@AuthenticationPrincipal UtilisateurPrincipal p,@PathVariable Long id,@Valid @RequestBody FormationRequest r) {
        var f=formations.findByIdAndProfilProfessionnelUtilisateurId(id,p.getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Formation introuvable")); verifierDates(r.dateDebut(),r.dateFin()); appliquer(f,r); return formations.save(f);
    }
    @DeleteMapping("/formations/{id}") @ResponseStatus(HttpStatus.NO_CONTENT) public void supprimerFormation(@AuthenticationPrincipal UtilisateurPrincipal p,@PathVariable Long id) {
        formations.delete(formations.findByIdAndProfilProfessionnelUtilisateurId(id,p.getId()).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Formation introuvable")));
    }
    private bi.bss.backend.securite.entity.Utilisateur utilisateur(Long id) { return utilisateurs.findById(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Utilisateur introuvable")); }
    private bi.bss.backend.profilprofessionnel.entity.ProfilProfessionnel profil(Long id) { return profils.findByUtilisateurId(id).orElseThrow(()->new ResponseStatusException(HttpStatus.NOT_FOUND,"Profil professionnel introuvable")); }
    private static void appliquer(ExperienceProfessionnelle e,ExperienceRequest r){e.setPoste(r.poste());e.setOrganisation(r.organisation());e.setDescription(r.description());e.setDateDebut(r.dateDebut());e.setDateFin(r.dateFin());e.setEnCours(r.enCours());}
    private static void appliquer(FormationProfessionnelle f,FormationRequest r){f.setIntitule(r.intitule());f.setEtablissement(r.etablissement());f.setDescription(r.description());f.setDateDebut(r.dateDebut());f.setDateFin(r.dateFin());}
    private static void verifierDates(LocalDate debut,LocalDate fin){if(debut!=null&&fin!=null&&fin.isBefore(debut))throw new ResponseStatusException(HttpStatus.BAD_REQUEST,"Dates invalides");}
}
