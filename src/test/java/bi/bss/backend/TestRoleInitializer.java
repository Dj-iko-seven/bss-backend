package bi.bss.backend;

import bi.bss.backend.enums.CodeRole;
import bi.bss.backend.securite.entity.Role;
import bi.bss.backend.securite.repository.RoleRepository;
import bi.bss.backend.securite.entity.Permission;
import bi.bss.backend.securite.entity.RolePermission;
import bi.bss.backend.securite.repository.PermissionRepository;
import bi.bss.backend.securite.repository.RolePermissionRepository;
import bi.bss.backend.langue.entity.Langue;
import bi.bss.backend.langue.repository.LangueRepository;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Profile;
import org.springframework.core.annotation.Order;

@TestConfiguration
@Profile("test")
class TestRoleInitializer {
    @Bean
    @Order(0)
    ApplicationRunner seedTestRoles(RoleRepository roles, LangueRepository langues, PermissionRepository permissions, RolePermissionRepository rolePermissions) {
        return args -> {
            for (CodeRole code : CodeRole.values()) {
                if (roles.findByCode(code).isEmpty()) {
                    Role role = new Role();
                    role.setCode(code);
                    role.setLibelle(code.name());
                    role.setDescription("Role de test");
                    roles.save(role);
                }
            }
            for (String code : new String[]{"FR", "RN", "EN", "SW"}) {
                if (langues.findByCode(code).isEmpty()) {
                    Langue langue = new Langue(); langue.setCode(code); langue.setLibelle(code); langue.setEstDefaut("FR".equals(code)); langues.save(langue);
                }
            }
            String[] codes = {"UTILISATEUR_CONSULTER","UTILISATEUR_MODIFIER","UTILISATEUR_SUSPENDRE","ROLE_MODIFIER","PERMISSION_MODIFIER","CITOYEN_PROFIL_GERER","COMPETENCE_GERER","INSTITUTION_GERER","SERVICE_PUBLIC_CREER","SERVICE_PUBLIC_MODIFIER","PROCEDURE_GERER","DOCUMENT_GERER","PUBLIC_AGENT_DEMANDE_SOUMETTRE","PUBLIC_AGENT_DEMANDE_EXAMINER","PUBLIC_AGENT_VALIDER","ASSISTANCE_DEMANDE_CREER","ASSISTANCE_REPONDRE","CMS_GERER","CMS_PUBLIER","LANGUE_GERER","NOTIFICATION_CONFIGURER","AUDIT_CONSULTER"};
            Role admin = roles.findByCode(CodeRole.SUPER_ADMINISTRATEUR).orElseThrow();
            for (String code : codes) {
                Permission permission = permissions.findByCode(code).orElseGet(() -> { Permission p = new Permission(); p.setCode(code); p.setLibelle(code); p.setModule("TEST"); return permissions.save(p); });
                boolean assigned = rolePermissions.findByRoleId(admin.getId()).stream().anyMatch(rp -> rp.getPermission().getId().equals(permission.getId()));
                if (!assigned) { RolePermission rp = new RolePermission(); rp.setRole(admin); rp.setPermission(permission); rolePermissions.save(rp); }
            }
        };
    }
}
