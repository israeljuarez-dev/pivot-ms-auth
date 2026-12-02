package com.proyecto_final.ms_auth.application.service;


import com.proyecto_final.ms_auth.application.port.in.dto.LoginDto;
import com.proyecto_final.ms_auth.application.port.in.dto.LoginResultDto;
import com.proyecto_final.ms_auth.application.port.out.PasswordEncoderPort;
import com.proyecto_final.ms_auth.application.port.out.TokenProviderPort;
import com.proyecto_final.ms_auth.application.port.out.UserRepositoryPort;
import com.proyecto_final.ms_auth.domain.exception.InvalidCredentialsException;
import com.proyecto_final.ms_auth.domain.model.User;
import com.proyecto_final.ms_auth.support.UserMother;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.observers.TestObserver;
import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("LoginService")
class LoginServiceTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private PasswordEncoderPort passwordEncoderPort;

    @Mock
    private TokenProviderPort tokenProviderPort;

    @InjectMocks
    private LoginService loginService;

    @Nested
    @DisplayName("login")
    class Login {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("login - credenciales validas - retorna el token y la expiracion")
            void login_validCredentials_returnsTokenAndExpiration() {
                // Arrange
                LoginDto dto = UserMother.loginDto();
                User user = UserMother.activeClientUser();
                Instant expiresAt = UserMother.FIXED_INSTANT.plusSeconds(3600);
                when(userRepositoryPort.findActiveByUsername(dto.username())).thenReturn(Maybe.just(user));
                when(passwordEncoderPort.matches(dto.rawPassword(), user.getPasswordHash())).thenReturn(true);
                when(tokenProviderPort.generateToken(user)).thenReturn("jwt-token");
                when(tokenProviderPort.resolveExpiration("jwt-token")).thenReturn(expiresAt);

                // Act
                TestObserver<LoginResultDto> testObserver = loginService.login(dto).test();

                // Assert
                testObserver.assertComplete();
                LoginResultDto result = testObserver.values().get(0);
                assertNotNull(result);
                assertEquals("jwt-token", result.token());
                assertEquals(expiresAt, result.expiresAt());
            }
        }

        @Nested
        @Tag("error-case")
        @DisplayName("Casos de error")
        class ErrorCases {

            @Test
            @DisplayName("login - usuario inexistente o inactivo - lanza InvalidCredentialsException")
            void login_missingOrInactiveUser_throwsInvalidCredentials() {
                // Arrange
                LoginDto dto = UserMother.loginDto();
                when(userRepositoryPort.findActiveByUsername(dto.username())).thenReturn(Maybe.empty());

                // Act
                TestObserver<LoginResultDto> testObserver = loginService.login(dto).test();

                // Assert
                testObserver.assertError(InvalidCredentialsException.class);
            }

            @Test
            @DisplayName("login - contrasena incorrecta - lanza InvalidCredentialsException sin generar token")
            void login_wrongPassword_throwsInvalidCredentialsWithoutGeneratingToken() {
                // Arrange
                LoginDto dto = UserMother.loginDto();
                User user = UserMother.activeClientUser();
                when(userRepositoryPort.findActiveByUsername(dto.username())).thenReturn(Maybe.just(user));
                when(passwordEncoderPort.matches(dto.rawPassword(), user.getPasswordHash())).thenReturn(false);

                // Act
                TestObserver<LoginResultDto> testObserver = loginService.login(dto).test();

                // Assert
                testObserver.assertError(InvalidCredentialsException.class);
            }
        }

        @Nested
        @Tag("unexpected-case")
        @DisplayName("Casos inesperados")
        class UnexpectedCases {

            @Test
            @DisplayName("login - el repositorio falla con error no declarado - propaga el error")
            void login_repositoryFailsWithUnexpectedError_propagatesError() {
                // Arrange
                LoginDto dto = UserMother.loginDto();
                RuntimeException databaseError = new RuntimeException("Mongo connection lost");
                when(userRepositoryPort.findActiveByUsername(dto.username())).thenReturn(Maybe.error(databaseError));

                // Act
                TestObserver<LoginResultDto> testObserver = loginService.login(dto).test();

                // Assert
                testObserver.assertError(databaseError);
            }
        }
    }
}
