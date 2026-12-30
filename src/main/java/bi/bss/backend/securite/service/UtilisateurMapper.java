package bi.bss.backend.securite.service;

import bi.bss.backend.common.util.RoleNormalisation;
import bi.bss.backend.securite.dto.AuthDtos;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.repository.UtilisateurRoleRepository;
import bi.bss.backend.securite.repository.VerificationAdresseEmailRepository;
import bi.bss.backend.securite.repository.VerificationTelephoneRepository;
import bi.bss.backend.langue.repository.PreferenceLangueUtilisateurRepository;
import org.springframework.stereotype.Component;

import java.util.LinkedHashSet;
import java.util.Set;

@Component
public class UtilisateurMapper {

    private final UtilisateurRoleRepository utilisateurRoleRepository;
    private final VerificationAdresseEmailRepository verificationEmailRepository;
    private final VerificationTelephoneRepository verificationTelephoneRepository;
    private final PreferenceLangueUtilisateurRepository preferenceLangueRepository;

    public UtilisateurMapper(UtilisateurRoleRepository utilisateurRoleRepository,
                             VerificationAdresseEmailRepository verificationEmailRepository,
                             VerificationTelephoneRepository verificationTelephoneRepository,
                             PreferenceLangueUtilisateurRepository preferenceLangueRepository) {
        this.utilisateurRoleRepository = utilisateurRoleRepository;
        this.verificationEmailRepository = verificationEmailRepository;
        this.verificationTelephoneRepository = verificationTelephoneRepository;
        this.preferenceLangueRepository = preferenceLangueRepository;
    }

    public AuthDtos.UtilisateurReponse versReponse(Utilisateur utilisateur) {
        Set<String> roles = new LinkedHashSet<>();
        utilisateurRoleRepository.findByUtilisateurId(utilisateur.getId()).forEach(attribution -> {
            if (attribution.getRole() != null && attribution.getRole().getCode() != null) {
                roles.add(RoleNormalisation.normaliserCode(attribution.getRole().getCode().name()));
            }
        });
        boolean emailVerifie = verificationEmailRepository
                .existsByUtilisateurIdAndEstVerifieTrue(utilisateur.getId());
        boolean telephoneVerifie = verificationTelephoneRepository
                .existsByUtilisateurIdAndEstVerifieTrue(utilisateur.getId());
        String codeLangue = preferenceLangueRepository.findByUtilisateurId(utilisateur.getId())
                .map(preference -> preference.getLangue().getCode())
                .orElse(null);
        return new AuthDtos.UtilisateurReponse(
                utilisateur.getId(),
                utilisateur.getReferencePublique(),
                utilisateur.getAdresseEmail(),
                utilisateur.getTelephone(),
                utilisateur.getStatutCompte(),
                roles,
                emailVerifie,
                telephoneVerifie,
                codeLangue,
                utilisateur.getDateCreation()
        );
    }
}
