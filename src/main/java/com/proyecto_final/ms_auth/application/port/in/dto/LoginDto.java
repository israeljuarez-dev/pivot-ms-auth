package com.proyecto_final.ms_auth.application.port.in.dto;

import lombok.Builder;

@Builder
public record LoginDto(String username, String rawPassword) {
}
