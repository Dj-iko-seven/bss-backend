package bi.bss.backend.appeldoffres.dto;

import jakarta.validation.constraints.Size;

public record SoumissionRequest(@Size(max = 10000) String message) {}
