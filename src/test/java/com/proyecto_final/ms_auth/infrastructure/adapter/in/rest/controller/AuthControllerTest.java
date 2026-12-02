package com.proyecto_final.ms_auth.infrastructure.adapter.in.rest.controller;


import com.proyecto_final.ms_auth.application.port.in.dto.LoginResultDto;
import com.proyecto_final.ms_auth.application.port.in.use_cases.LoginUseCase;
import com.proyecto_final.ms_auth.application.port.in.use_cases.RegisterUserUseCase;
import com.proyecto_final.ms_auth.domain.exception.DuplicateUsernameException;
import com.proyecto_final.ms_auth.domain.exception.InvalidCredentialsException;
import com.proyecto_final.ms_auth.domain.model.RoleEnum;
import com.proyecto_final.ms_auth.domain.model.User;
import com.proyecto_final.ms_auth.infrastructure.adapter.in.rest.dto.request.LoginRequestDto;
import com.proyecto_final.ms_auth.infrastructure.adapter.in.rest.dto.request.RegisterUserRequestDto;
import com.proyecto_final.ms_auth.infrastructure.adapter.in.rest.exception.GlobalExceptionHandler;
import com.proyecto_final.ms_auth.infrastructure.adapter.in.rest.mapper.AuthRestMapper;
import com.proyecto_final.ms_auth.support.UserMother;
import io.reactivex.rxjava3.core.Single;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuthController")
class AuthControllerTest {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-01-10T10:00:00Z");

    @Mock
    private RegisterUserUseCase registerUserUseCase;

    @Mock
    private LoginUseCase loginUseCase;

    private WebTestClient webTestClient;

    @BeforeEach
    void setUp() {
        AuthRestMapper authRestMapper = new AuthRestMapper();
        AuthController authController = new AuthController(registerUserUseCase, loginUseCase, authRestMapper);
        Clock fixedClock = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);

        webTestClient = WebTestClient.bindToController(authController)
                .controllerAdvice(new GlobalExceptionHandler(fixedClock))
                .build();
    }

    @Nested
    @DisplayName("POST /auth/register")
    class Register {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("register - solicitud valida - retorna 201 con el usuario creado")
            void register_validRequest_returns201WithCreatedUser() {
                // Arrange
                RegisterUserRequestDto request = RegisterUserRequestDto.builder()
                        .username(UserMother.VALID_USERNAME)
                        .password(UserMother.VALID_RAW_PASSWORD)
                        .role(RoleEnum.CLIENT)
                        .build();
                User created = UserMother.activeClientUser();
                when(registerUserUseCase.register(any())).thenReturn(Single.just(created));

                // Act + Assert
                webTestClient.post().uri("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(request)
                        .exchange()
                        .expectStatus().isCreated();
            }
        }

        @Nested
        @Tag("error-case")
        @DisplayName("Casos de error")
        class ErrorCases {

            @Test
            @DisplayName("register - username ya existe - retorna 409")
            void register_duplicateUsername_returns409() {
                // Arrange
                RegisterUserRequestDto request = RegisterUserRequestDto.builder()
                        .username(UserMother.VALID_USERNAME)
                        .password(UserMother.VALID_RAW_PASSWORD)
                        .role(RoleEnum.CLIENT)
                        .build();
                when(registerUserUseCase.register(any()))
                        .thenReturn(Single.error(new DuplicateUsernameException(UserMother.VALID_USERNAME)));

                // Act + Assert
                webTestClient.post().uri("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(request)
                        .exchange()
                        .expectStatus().isEqualTo(409);
            }

            @Test
            @DisplayName("register - password demasiado corta - retorna 400")
            void register_passwordTooShort_returns400() {
                // Arrange
                RegisterUserRequestDto request = RegisterUserRequestDto.builder()
                        .username(UserMother.VALID_USERNAME)
                        .password("short")
                        .role(RoleEnum.CLIENT)
                        .build();

                // Act + Assert
                webTestClient.post().uri("/auth/register")
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(request)
                        .exchange()
                        .expectStatus().isBadRequest();
            }
        }
    }

    @Nested
    @DisplayName("POST /auth/login")
    class Login {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("login - credenciales validas - retorna 200 con el token")
            void login_validCredentials_returns200WithToken() {
                // Arrange
                LoginRequestDto request = LoginRequestDto.builder()
                        .username(UserMother.VALID_USERNAME)
                        .password(UserMother.VALID_RAW_PASSWORD)
                        .build();
                LoginResultDto result = LoginResultDto.builder()
                        .token("jwt-token")
                        .username(UserMother.VALID_USERNAME)
                        .roles(java.util.Set.of(RoleEnum.CLIENT))
                        .expiresAt(FIXED_INSTANT.plusSeconds(3600))
                        .build();
                when(loginUseCase.login(any())).thenReturn(Single.just(result));

                // Act + Assert
                webTestClient.post().uri("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(request)
                        .exchange()
                        .expectStatus().isOk();
            }
        }

        @Nested
        @Tag("error-case")
        @DisplayName("Casos de error")
        class ErrorCases {

            @Test
            @DisplayName("login - credenciales invalidas - retorna 401")
            void login_invalidCredentials_returns401() {
                // Arrange
                LoginRequestDto request = LoginRequestDto.builder()
                        .username(UserMother.VALID_USERNAME)
                        .password("wrong-password")
                        .build();
                when(loginUseCase.login(any())).thenReturn(Single.error(new InvalidCredentialsException()));

                // Act + Assert
                webTestClient.post().uri("/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .bodyValue(request)
                        .exchange()
                        .expectStatus().isUnauthorized();
            }
        }
    }
}
