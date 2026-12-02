package com.proyecto_final.ms_auth.support;

import com.proyecto_final.ms_auth.application.port.in.dto.LoginDto;
import com.proyecto_final.ms_auth.application.port.in.dto.RegisterUserDto;
import com.proyecto_final.ms_auth.domain.model.RoleEnum;
import com.proyecto_final.ms_auth.domain.model.User;
import java.time.Instant;
import java.util.Set;

public final class UserMother {

    public static final String VALID_USER_ID = "user-001";
    public static final String VALID_USERNAME = "jperez";
    public static final String VALID_RAW_PASSWORD = "Secret123";
    public static final String ENCODED_PASSWORD = "$2a$10$encodedHashPlaceholder";
    public static final Instant FIXED_INSTANT = Instant.parse("2026-01-10T10:00:00Z");

    private UserMother() {
    }

    public static User activeClientUser() {
        return User.builder()
                .id(VALID_USER_ID)
                .username(VALID_USERNAME)
                .passwordHash(ENCODED_PASSWORD)
                .roles(Set.of(RoleEnum.CLIENT))
                .isActive(true)
                .createdAt(FIXED_INSTANT)
                .updatedAt(FIXED_INSTANT)
                .build();
    }

    public static RegisterUserDto registerClientDto() {
        return RegisterUserDto.builder()
                .username(VALID_USERNAME)
                .rawPassword(VALID_RAW_PASSWORD)
                .role(RoleEnum.CLIENT)
                .build();
    }

    public static LoginDto loginDto() {
        return LoginDto.builder().username(VALID_USERNAME).rawPassword(VALID_RAW_PASSWORD).build();
    }
}