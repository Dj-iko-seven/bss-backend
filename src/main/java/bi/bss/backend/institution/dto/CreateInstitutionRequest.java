package bi.bss.backend.institution.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateInstitutionRequest(
        @NotBlank @Size(max = 50) String code,
        @NotBlank @Size(max = 150) String name,
        @NotBlank @Size(max = 50) String type,
        @Pattern(regexp = "ACTIVE|INACTIVE|SUSPENDED", message = "Statut invalide") String status,
        @Email @Size(max = 150) String contactEmail,
        @Size(max = 40) String contactPhone,
        @Size(max = 2000) String address
) {
}
