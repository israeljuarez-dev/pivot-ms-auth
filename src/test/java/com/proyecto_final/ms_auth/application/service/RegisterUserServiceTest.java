package com.proyecto_final.ms_auth.application.service;

import com.proyecto_final.ms_auth.application.port.in.dto.RegisterUserDto;
import com.proyecto_final.ms_auth.application.port.out.PasswordEncoderPort;
import com.proyecto_final.ms_auth.application.port.out.UserRepositoryPort;
import com.proyecto_final.ms_auth.domain.exception.DuplicateUsernameException;
import com.proyecto_final.ms_auth.domain.model.User;
import com.proyecto_final.ms_auth.support.UserMother;
import io.reactivex.rxjava3.core.Single;
import io.reactivex.rxjava3.observers.TestObserver;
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

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("RegisterUserService")
class RegisterUserServiceTest {

    private static final Instant FIXED_INSTANT = Instant.parse("2026-01-10T10:00:00Z");

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @Mock
    private PasswordEncoderPort passwordEncoderPort;

    private RegisterUserService registerUserService;

    @BeforeEach
    void setUp() {
        Clock clock = Clock.fixed(FIXED_INSTANT, ZoneOffset.UTC);
        registerUserService = new RegisterUserService(userRepositoryPort, passwordEncoderPort, clock);
    }

    @Nested
    @DisplayName("register")
    class Register {

        @Nested
        @Tag("success-case")
        @DisplayName("Casos de exito")
        class SuccessCases {

            @Test
            @DisplayName("register - username disponible - crea el usuario con la contrasena cifrada")
            void register_availableUsername_createsUserWithEncodedPassword() {
                // Arrange
                RegisterUserDto dto = UserMother.registerClientDto();
                when(userRepositoryPort.existsActiveByUsername(dto.username())).thenReturn(Single.just(false));
                when(passwordEncoderPort.encode(dto.rawPassword())).thenReturn(UserMother.ENCODED_PASSWORD);
                when(userRepositoryPort.save(any(User.class)))
                        .thenAnswer(invocation -> Single.just(invocation.getArgument(0)));

                // Act
                TestObserver<User> testObserver = registerUserService.register(dto).test();

                // Assert
                testObserver.assertComplete();
                User saved = testObserver.values().get(0);
                assertNotNull(saved);
                assertAll(
                        () -> assertEquals(dto.username(), saved.getUsername()),
                        () -> assertEquals(UserMother.ENCODED_PASSWORD, saved.getPasswordHash()),
                        () -> assertTrue(saved.isActive()),
                        () -> assertEquals(FIXED_INSTANT, saved.getCreatedAt())
                );
            }
        }

        @Nested
        @Tag("error-case")
        @DisplayName("Casos de error")
        class ErrorCases {

            @Test
            @DisplayName("register - username ya existe - lanza DuplicateUsernameException sin guardar")
            void register_duplicateUsername_throwsDuplicateWithoutSaving() {
                // Arrange
                RegisterUserDto dto = UserMother.registerClientDto();
                when(userRepositoryPort.existsActiveByUsername(dto.username())).thenReturn(Single.just(true));

                // Act
                TestObserver<User> testObserver = registerUserService.register(dto).test();

                // Assert
                testObserver.assertError(error ->
                        error instanceof DuplicateUsernameException
                                && ((DuplicateUsernameException) error).getUsername().equals(dto.username()));
                verify(userRepositoryPort, never()).save(any());
                verify(passwordEncoderPort, never()).encode(any());
            }
        }

        @Nested
        @Tag("unexpected-case")
        @DisplayName("Casos inesperados")
        class UnexpectedCases {

            @Test
            @DisplayName("register - la verificacion de duplicado falla con error no declarado - propaga el error")
            void register_existsCheckFailsWithUnexpectedError_propagatesError() {
                // Arrange
                RegisterUserDto dto = UserMother.registerClientDto();
                RuntimeException databaseError = new RuntimeException("Mongo connection lost");
                when(userRepositoryPort.existsActiveByUsername(dto.username()))
                        .thenReturn(Single.error(databaseError));

                // Act
                TestObserver<User> testObserver = registerUserService.register(dto).test();

                // Assert
                testObserver.assertError(databaseError);
                verify(userRepositoryPort, never()).save(any());
            }
        }
    }
}
