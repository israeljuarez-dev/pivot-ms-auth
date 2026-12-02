package com.proyecto_final.ms_auth.infrastructure.adapter.in.rest.dto.response;


import com.proyecto_final.ms_auth.domain.model.RoleEnum;
import java.time.Instant;
import java.util.Set;
import lombok.Builder;

@Builder
public record UserResponseDto(String id, String username, Set<RoleEnum> roles, Instant createdAt) {
}