package bi.bss.backend.securite.service;

import bi.bss.backend.common.exception.RessourceNotFoundException;
import bi.bss.backend.securite.dto.AuthDtos;
import bi.bss.backend.securite.entity.Permission;
import bi.bss.backend.securite.entity.Role;
import bi.bss.backend.securite.entity.RolePermission;
import bi.bss.backend.securite.repository.PermissionRepository;
import bi.bss.backend.securite.repository.RolePermissionRepository;
import bi.bss.backend.securite.repository.RoleRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
public class RbacService {

    private final RoleRepository roleRepository;
    private final PermissionRepository permissionRepository;
    private final RolePermissionRepository rolePermissionRepository;

    public RbacService(RoleRepository roleRepository,
                       PermissionRepository permissionRepository,
                       RolePermissionRepository rolePermissionRepository) {
        this.roleRepository = roleRepository;
        this.permissionRepository = permissionRepository;
        this.rolePermissionRepository = rolePermissionRepository;
    }

    @Transactional(readOnly = true)
    public List<AuthDtos.RoleReponse> listerRoles() {
        return roleRepository.findAll().stream().map(this::mapperRole).toList();
    }

    @Transactional(readOnly = true)
    public List<AuthDtos.PermissionReponse> listerPermissions() {
        return permissionRepository.findAll().stream()
                .map(permission -> new AuthDtos.PermissionReponse(permission.getId(), permission.getCode(),
                        permission.getLibelle(), permission.getModule()))
                .toList();
    }

    @Transactional
    public AuthDtos.RoleReponse assignerPermissions(Long roleId, Set<String> codesPermissions) {
        Role role = roleRepository.findById(roleId)
                .orElseThrow(() -> new RessourceNotFoundException("Role", roleId));
        rolePermissionRepository.deleteAll(rolePermissionRepository.findByRoleId(roleId));
        if (codesPermissions != null) {
            for (String code : codesPermissions) {
                Permission permission = permissionRepository.findByCode(code)
                        .orElseThrow(() -> new RessourceNotFoundException("Permission", code));
                RolePermission rolePermission = new RolePermission();
                rolePermission.setRole(role);
                rolePermission.setPermission(permission);
                rolePermissionRepository.save(rolePermission);
            }
        }
        return mapperRole(role);
    }

    private AuthDtos.RoleReponse mapperRole(Role role) {
        Set<String> permissions = new LinkedHashSet<>();
        rolePermissionRepository.findByRoleId(role.getId()).forEach(rolePermission -> {
            if (rolePermission.getPermission() != null) {
                permissions.add(rolePermission.getPermission().getCode());
            }
        });
        return new AuthDtos.RoleReponse(role.getId(), role.getCode(), role.getLibelle(),
                role.getDescription(), permissions);
    }
}
