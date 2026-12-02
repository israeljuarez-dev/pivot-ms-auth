package com.proyecto_final.ms_auth.application.port.in.dto;

import com.proyecto_final.ms_auth.domain.model.RoleEnum;
import lombok.Builder;

@Builder
public record RegisterUserDto(String username, String rawPassword, RoleEnum role) {
}
