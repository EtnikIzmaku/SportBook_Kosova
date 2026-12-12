package com.sportbook.presentation.common.security.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Pattern;
import java.util.Set;

public record UserRolesRequest(
        @NotEmpty Set<@Pattern(regexp = "PLAYER|OWNER|ADMIN") String> roles) {
}
