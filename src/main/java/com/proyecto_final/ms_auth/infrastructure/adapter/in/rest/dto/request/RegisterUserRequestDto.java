package com.proyecto_final.ms_auth.infrastructure.adapter.in.rest.dto.request;

import com.proyecto_final.ms_auth.domain.model.RoleEnum;
import com.proyecto_final.ms_auth.infrastructure.adapter.in.rest.validation.AuthValidationConstants;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record RegisterUserRequestDto(

        @NotNull(message = "username is required")
        @Size(min = AuthValidationConstants.USERNAME_MIN_LENGTH, max = AuthValidationConstants.USERNAME_MAX_LENGTH,
                message = "username must have between 4 and 50 characters")
        String username,

        @NotNull(message = "password is required")
        @Size(min = AuthValidationConstants.PASSWORD_MIN_LENGTH, max = AuthValidationConstants.PASSWORD_MAX_LENGTH,
                message = "password must have between 8 and 100 characters")
        String password,

        @NotNull(message = "role is required")
        RoleEnum role) {
}
