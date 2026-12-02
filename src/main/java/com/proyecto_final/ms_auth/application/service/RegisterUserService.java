package com.proyecto_final.ms_auth.application.service;

import com.proyecto_final.ms_auth.application.port.in.dto.RegisterUserDto;
import com.proyecto_final.ms_auth.application.port.in.use_cases.RegisterUserUseCase;
import com.proyecto_final.ms_auth.application.port.out.PasswordEncoderPort;
import com.proyecto_final.ms_auth.application.port.out.UserRepositoryPort;
import com.proyecto_final.ms_auth.domain.exception.DuplicateUsernameException;
import com.proyecto_final.ms_auth.domain.model.User;
import io.reactivex.rxjava3.core.Single;
import java.time.Clock;
import java.time.Instant;
import java.util.Set;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class RegisterUserService implements RegisterUserUseCase {

    private final UserRepositoryPort userRepositoryPort;
    private final PasswordEncoderPort passwordEncoderPort;
    private final Clock clock;

    @Override
    public Single<User> register(RegisterUserDto registerUserDto) {
        return userRepositoryPort.existsActiveByUsername(registerUserDto.username())
                .flatMap(alreadyExists -> saveIfNotDuplicated(registerUserDto, alreadyExists));
    }

    private Single<User> saveIfNotDuplicated(RegisterUserDto registerUserDto, boolean alreadyExists) {
        if (alreadyExists) {
            log.warn("Registration rejected, username {} is already taken", registerUserDto.username());
            return Single.error(new DuplicateUsernameException(registerUserDto.username()));
        }
        return userRepositoryPort.save(buildNewUser(registerUserDto));
    }

    private User buildNewUser(RegisterUserDto registerUserDto) {
        Instant now = clock.instant();
        return User.builder()
                .username(registerUserDto.username())
                .passwordHash(passwordEncoderPort.encode(registerUserDto.rawPassword()))
                .roles(Set.of(registerUserDto.role()))
                .isActive(true)
                .createdAt(now)
                .updatedAt(now)
                .build();
    }
}
