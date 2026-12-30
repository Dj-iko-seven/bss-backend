package bi.bss.backend.securite.security;

import bi.bss.backend.common.util.RoleNormalisation;
import bi.bss.backend.enums.StatutCompte;
import bi.bss.backend.securite.entity.Utilisateur;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.Set;

public class UtilisateurPrincipal implements UserDetails {

    private final Long id;
    private final String email;
    private final String motDePasse;
    private final StatutCompte statutCompte;
    private final Set<String> roles;
    private final Collection<? extends GrantedAuthority> autorites;

    public UtilisateurPrincipal(Utilisateur utilisateur,
                                Set<String> roles,
                                Collection<? extends GrantedAuthority> autorites) {
        this.id = utilisateur.getId();
        this.email = utilisateur.getAdresseEmail();
        this.motDePasse = utilisateur.getMotDePasse();
        this.statutCompte = utilisateur.getStatutCompte();
        this.roles = RoleNormalisation.normaliserRoles(roles);
        this.autorites = RoleNormalisation.normaliserAutorites(autorites);
    }

    public Long getId() {
        return id;
    }

    public Set<String> getRoles() {
        return roles;
    }

    public StatutCompte getStatutCompte() {
        return statutCompte;
    }

    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return autorites;
    }

    @Override
    public String getPassword() {
        return motDePasse;
    }

    @Override
    public String getUsername() {
        return email;
    }

    @Override
    public boolean isAccountNonExpired() {
        return true;
    }

    @Override
    public boolean isAccountNonLocked() {
        return statutCompte != StatutCompte.SUSPENDU;
    }

    @Override
    public boolean isCredentialsNonExpired() {
        return true;
    }

    @Override
    public boolean isEnabled() {
        return statutCompte == StatutCompte.ACTIF;
    }
}
