package bi.bss.backend.securite.controller;

import bi.bss.backend.common.dto.MessageResponse;
import bi.bss.backend.securite.dto.AuthDtos;
import bi.bss.backend.securite.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/auth")
@Tag(name = "Authentification", description = "Inscription, connexion, sessions, vérification et mot de passe.")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @Operation(summary = "Inscription citoyen")
    @PostMapping("/inscription/citoyen")
    public ResponseEntity<AuthDtos.UtilisateurReponse> inscrireCitoyen(
            @Valid @RequestBody AuthDtos.InscriptionCitoyenRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.inscrireCitoyen(requete));
    }

    @Operation(summary = "Inscription entreprise")
    @PostMapping("/inscription/entreprise")
    public ResponseEntity<AuthDtos.UtilisateurReponse> inscrireEntreprise(
            @Valid @RequestBody AuthDtos.InscriptionEntrepriseRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.inscrireEntreprise(requete));
    }

    @GetMapping("/inscription/options")
    public List<AuthDtos.OptionInscription> optionsInscription() {
        return authService.optionsInscription();
    }

    @PostMapping("/inscription")
    public ResponseEntity<AuthDtos.InscriptionReponse> inscrire(
            @Valid @RequestBody AuthDtos.InscriptionUnifieeRequete requete) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.inscrire(requete));
    }

    @Operation(summary = "Connexion (JWT)")
    @PostMapping("/connexion")
    public AuthDtos.JetonReponse connecter(@Valid @RequestBody AuthDtos.ConnexionRequete requete,
                                           HttpServletRequest httpRequete) {
        return authService.connecter(requete, httpRequete);
    }

    @PostMapping("/deconnexion")
    public MessageResponse deconnecter(HttpServletRequest httpRequete) {
        authService.deconnecter(httpRequete);
        return new MessageResponse("Deconnexion effectuee");
    }

    @GetMapping("/moi")
    public AuthDtos.UtilisateurReponse profilCourant() {
        return authService.profilCourant();
    }

    @PutMapping("/moi")
    public AuthDtos.UtilisateurReponse mettreAJourProfil(
            @Valid @RequestBody AuthDtos.MiseAJourProfilRequete requete) {
        return authService.mettreAJourProfil(requete);
    }

    @PutMapping("/mot-de-passe")
    public MessageResponse changerMotDePasse(
            @Valid @RequestBody AuthDtos.ChangementMotDePasseRequete requete) {
        authService.changerMotDePasse(requete);
        return new MessageResponse("Mot de passe modifie avec succes");
    }

    @PostMapping("/mot-de-passe/oublie")
    public MessageResponse demanderReinitialisation(
            @Valid @RequestBody AuthDtos.MotDePasseOublieRequete requete) {
        authService.demanderReinitialisationMotDePasse(requete);
        return new MessageResponse("Si un compte existe pour cet email, un lien a ete envoye");
    }

    @PostMapping("/mot-de-passe/reinitialiser")
    public MessageResponse reinitialiser(
            @Valid @RequestBody AuthDtos.ReinitialisationMotDePasseRequete requete) {
        authService.reinitialiserMotDePasse(requete);
        return new MessageResponse("Mot de passe reinitialise avec succes");
    }

    @PostMapping("/verification/email/demander")
    public MessageResponse demanderVerificationEmail() {
        authService.demanderVerificationEmail();
        return new MessageResponse("Un code de verification a ete envoye");
    }

    @PostMapping("/verification/email/confirmer")
    public MessageResponse confirmerVerificationEmail(
            @Valid @RequestBody AuthDtos.VerifierCodeRequete requete) {
        authService.confirmerVerificationEmail(requete);
        return new MessageResponse("Adresse email verifiee");
    }

    @PostMapping("/verification/telephone/demander")
    public MessageResponse demanderVerificationTelephone() {
        authService.demanderVerificationTelephone();
        return new MessageResponse("Un code de verification a ete envoye");
    }

    @PostMapping("/verification/telephone/confirmer")
    public MessageResponse confirmerVerificationTelephone(
            @Valid @RequestBody AuthDtos.VerifierCodeRequete requete) {
        authService.confirmerVerificationTelephone(requete);
        return new MessageResponse("Telephone verifie");
    }

    @GetMapping("/sessions")
    public List<AuthDtos.SessionReponse> listerSessions() {
        return authService.listerSessions();
    }

    @DeleteMapping("/sessions/{id}")
    public MessageResponse revoquerSession(@PathVariable Long id) {
        authService.revoquerSession(id);
        return new MessageResponse("Session revoquee");
    }
}
