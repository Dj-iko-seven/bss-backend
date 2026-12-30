package bi.bss.backend.enums;

import bi.bss.backend.common.util.RoleNormalisation;
import com.fasterxml.jackson.annotation.JsonCreator;

public enum CodeRole {
    SUPER_ADMIN,
    PUBLIC_AGENT,
    ENTREPRISE,
    CITOYEN;

    @JsonCreator
    public static CodeRole depuis(String code) {
        String normalise = RoleNormalisation.normaliserCode(code);
        return normalise == null ? null : CodeRole.valueOf(normalise);
    }
}
