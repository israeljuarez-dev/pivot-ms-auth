package com.proyecto_final.ms_auth.infrastructure.adapter.in.rest.mapper;

import com.proyecto_final.ms_auth.application.port.in.dto.LoginDto;
import com.proyecto_final.ms_auth.application.port.in.dto.LoginResultDto;
import com.proyecto_final.ms_auth.application.port.in.dto.RegisterUserDto;
import com.proyecto_final.ms_auth.domain.model.User;
import com.proyecto_final.ms_auth.infrastructure.adapter.in.rest.dto.request.LoginRequestDto;
import com.proyecto_final.ms_auth.infrastructure.adapter.in.rest.dto.request.RegisterUserRequestDto;
import com.proyecto_final.ms_auth.infrastructure.adapter.in.rest.dto.response.LoginResponseDto;
import com.proyecto_final.ms_auth.infrastructure.adapter.in.rest.dto.response.UserResponseDto;
import org.springframework.stereotype.Component;

@Component
public class AuthRestMapper {

    public RegisterUserDto toRegisterDto(RegisterUserRequestDto request) {
        return RegisterUserDto.builder()
                .username(request.username())
                .rawPassword(request.password())
                .role(request.role())
                .build();
    }

    public LoginDto toLoginDto(LoginRequestDto request) {
        return LoginDto.builder().username(request.username()).rawPassword(request.password()).build();
    }

    public UserResponseDto toResponse(User user) {
        return UserResponseDto.builder()
                .id(user.getId())
                .username(user.getUsername())
                .roles(user.getRoles())
                .createdAt(user.getCreatedAt())
                .build();
    }

    public LoginResponseDto toResponse(LoginResultDto loginResultDto) {
        return LoginResponseDto.builder()
                .token(loginResultDto.token())
                .username(loginResultDto.username())
                .roles(loginResultDto.roles())
                .expiresAt(loginResultDto.expiresAt())
                .build();
    }
}
