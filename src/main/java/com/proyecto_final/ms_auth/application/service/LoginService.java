package com.proyecto_final.ms_auth.application.service;

import com.proyecto_final.ms_auth.application.port.in.dto.LoginDto;
import com.proyecto_final.ms_auth.application.port.in.dto.LoginResultDto;
import com.proyecto_final.ms_auth.application.port.in.use_cases.LoginUseCase;
import com.proyecto_final.ms_auth.application.port.out.PasswordEncoderPort;
import com.proyecto_final.ms_auth.application.port.out.TokenProviderPort;
import com.proyecto_final.ms_auth.application.port.out.UserRepositoryPort;
import com.proyecto_final.ms_auth.domain.exception.InvalidCredentialsException;
import com.proyecto_final.ms_auth.domain.model.User;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor
public class LoginService implements LoginUseCase {

    private final UserRepositoryPort userRepositoryPort;
    private final PasswordEncoderPort passwordEncoderPort;
    private final TokenProviderPort tokenProviderPort;

    @Override
    public Single<LoginResultDto> login(LoginDto loginDto) {
        return userRepositoryPort.findActiveByUsername(loginDto.username())
                .switchIfEmpty(Single.defer(() -> {
                    log.warn("Login rejected, username {} not found or inactive", loginDto.username());
                    return Single.error(new InvalidCredentialsException());
                }))
                .map(user -> verifyPassword(user, loginDto.rawPassword()))
                .map(this::buildLoginResult);
    }

    private User verifyPassword(User user, String rawPassword) {
        if (!passwordEncoderPort.matches(rawPassword, user.getPasswordHash())) {
            log.warn("Login rejected, invalid password for username {}", user.getUsername());
            throw new InvalidCredentialsException();
        }
        return user;
    }

    private LoginResultDto buildLoginResult(User user) {
        String token = tokenProviderPort.generateToken(user);
        return LoginResultDto.builder()
                .token(token)
                .username(user.getUsername())
                .roles(user.getRoles())
                .expiresAt(tokenProviderPort.resolveExpiration(token))
                .build();
    }
}
