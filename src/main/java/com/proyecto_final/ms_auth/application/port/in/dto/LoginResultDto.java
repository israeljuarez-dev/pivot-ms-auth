package com.proyecto_final.ms_auth.application.port.in.dto;

import java.time.Instant;
import java.util.Set;
import com.proyecto_final.ms_auth.domain.model.RoleEnum;
import lombok.Builder;

@Builder
public record LoginResultDto(String token, String username, Set<RoleEnum> roles, Instant expiresAt) {
}
