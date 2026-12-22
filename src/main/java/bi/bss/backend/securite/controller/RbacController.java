package bi.bss.backend.securite.controller;

import bi.bss.backend.securite.dto.AuthDtos;
import bi.bss.backend.securite.service.RbacService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

import io.swagger.v3.oas.annotations.tags.Tag;
@Tag(name = "Securite - RBAC", description = "Gestion des roles et permissions.")
@RestController
@RequestMapping("/api")
public class RbacController {

    private final RbacService rbacService;

    public RbacController(RbacService rbacService) {
        this.rbacService = rbacService;
    }

    @GetMapping("/roles")
    @PreAuthorize("hasRole('SUPER_ADMINISTRATEUR')")
    public List<AuthDtos.RoleReponse> listerRoles() {
        return rbacService.listerRoles();
    }

    @GetMapping("/permissions")
    @PreAuthorize("hasRole('SUPER_ADMINISTRATEUR')")
    public List<AuthDtos.PermissionReponse> listerPermissions() {
        return rbacService.listerPermissions();
    }

    @PutMapping("/roles/{id}/permissions")
    @PreAuthorize("hasAuthority('ROLE_MODIFIER')")
    public AuthDtos.RoleReponse assignerPermissions(@PathVariable Long id,
                                                    @Valid @RequestBody AuthDtos.AssignationPermissionsRequete requete) {
        return rbacService.assignerPermissions(id, requete.permissions());
    }
}
