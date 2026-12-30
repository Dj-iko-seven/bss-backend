package bi.bss.backend.securite.security;

import bi.bss.backend.common.util.RoleNormalisation;
import bi.bss.backend.securite.entity.Permission;
import bi.bss.backend.securite.entity.Role;
import bi.bss.backend.securite.entity.Utilisateur;
import bi.bss.backend.securite.entity.UtilisateurRole;
import bi.bss.backend.securite.repository.RolePermissionRepository;
import bi.bss.backend.securite.repository.UtilisateurRepository;
import bi.bss.backend.securite.repository.UtilisateurRoleRepository;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class UtilisateurDetailsService implements UserDetailsService {

    private final UtilisateurRepository utilisateurRepository;
    private final UtilisateurRoleRepository utilisateurRoleRepository;
    private final RolePermissionRepository rolePermissionRepository;

    public UtilisateurDetailsService(UtilisateurRepository utilisateurRepository,
                                     UtilisateurRoleRepository utilisateurRoleRepository,
                                     RolePermissionRepository rolePermissionRepository) {
        this.utilisateurRepository = utilisateurRepository;
        this.utilisateurRoleRepository = utilisateurRoleRepository;
        this.rolePermissionRepository = rolePermissionRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String email) throws UsernameNotFoundException {
        Utilisateur utilisateur = utilisateurRepository.findByAdresseEmail(email)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable: " + email));
        return construire(utilisateur);
    }

    @Transactional(readOnly = true)
    public UserDetails loadUserById(Long id) {
        Utilisateur utilisateur = utilisateurRepository.findById(id)
                .orElseThrow(() -> new UsernameNotFoundException("Utilisateur introuvable: " + id));
        return construire(utilisateur);
    }

    @Transactional(readOnly = true)
    public UtilisateurPrincipal construire(Utilisateur utilisateur) {
        List<UtilisateurRole> attributions = utilisateurRoleRepository.findByUtilisateurId(utilisateur.getId());
        Set<String> roles = new LinkedHashSet<>();
        Set<GrantedAuthority> autorites = new LinkedHashSet<>();
        for (UtilisateurRole attribution : attributions) {
            Role role = attribution.getRole();
            if (role == null || role.getCode() == null) {
                continue;
            }
            String codeNormalise = RoleNormalisation.normaliserCode(role.getCode().name());
            roles.add(codeNormalise);
            autorites.add(new SimpleGrantedAuthority(RoleNormalisation.normaliserAutorite("ROLE_" + codeNormalise)));
            for (var rolePermission : rolePermissionRepository.findByRoleId(role.getId())) {
                Permission permission = rolePermission.getPermission();
                if (permission != null) {
                    autorites.add(new SimpleGrantedAuthority(permission.getCode()));
                }
            }
        }
        return new UtilisateurPrincipal(utilisateur, roles, autorites);
    }
}
