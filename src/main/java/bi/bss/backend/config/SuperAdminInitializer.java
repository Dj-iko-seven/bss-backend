package bi.bss.backend.config;

import bi.bss.backend.enums.CodeRole;
import bi.bss.backend.enums.StatutCompte;
import bi.bss.backend.securite.entity.Role;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.entity.UtilisateurRole;
import bi.bss.backend.securite.repository.RoleRepository;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import bi.bss.backend.securite.repository.UtilisateurRoleRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.Locale;

@Component
public class SuperAdminInitializer implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(SuperAdminInitializer.class);

    private final UtilisateurRepository utilisateurRepository;
    private final UtilisateurRoleRepository utilisateurRoleRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${bss.super-admin.email}")
    private String email;

    @Value("${bss.super-admin.mot-de-passe}")
    private String motDePasse;

    public SuperAdminInitializer(UtilisateurRepository utilisateurRepository,
                                 UtilisateurRoleRepository utilisateurRoleRepository,
                                 RoleRepository roleRepository,
                                 PasswordEncoder passwordEncoder) {
        this.utilisateurRepository = utilisateurRepository;
        this.utilisateurRoleRepository = utilisateurRoleRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        if (email == null || email.isBlank() || motDePasse == null || motDePasse.isBlank()) {
            log.warn("Initialisation du super administrateur ignorée: SUPER_ADMIN_EMAIL et SUPER_ADMIN_PASSWORD doivent être configurés");
            return;
        }
        if (utilisateurRoleRepository.existsByRoleCode(CodeRole.SUPER_ADMINISTRATEUR)) {
            return;
        }
        String emailNormalise = email.toLowerCase(Locale.ROOT).trim();
        if (utilisateurRepository.existsByAdresseEmail(emailNormalise)) {
            log.warn("Compte super admin non cree: l'email {} est deja utilise par un autre compte", emailNormalise);
            return;
        }
        Role role = roleRepository.findByCode(CodeRole.SUPER_ADMINISTRATEUR)
                .orElseThrow(() -> new IllegalStateException("Role SUPER_ADMINISTRATEUR introuvable"));
        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setAdresseEmail(emailNormalise);
        utilisateur.setMotDePasse(passwordEncoder.encode(motDePasse));
        utilisateur.setStatutCompte(StatutCompte.ACTIF);
        utilisateur.setEstSupprime(false);
        utilisateur = utilisateurRepository.save(utilisateur);

        UtilisateurRole attribution = new UtilisateurRole();
        attribution.setUtilisateur(utilisateur);
        attribution.setRole(role);
        utilisateurRoleRepository.save(attribution);
        log.info("Compte super admin initialise: {}", emailNormalise);
    }
}
