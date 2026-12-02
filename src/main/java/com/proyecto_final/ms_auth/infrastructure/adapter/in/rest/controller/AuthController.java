package com.proyecto_final.ms_auth.infrastructure.adapter.in.rest.controller;

import com.proyecto_final.ms_auth.application.port.in.use_cases.LoginUseCase;
import com.proyecto_final.ms_auth.application.port.in.use_cases.RegisterUserUseCase;
import com.proyecto_final.ms_auth.infrastructure.adapter.in.rest.dto.request.LoginRequestDto;
import com.proyecto_final.ms_auth.infrastructure.adapter.in.rest.dto.request.RegisterUserRequestDto;
import com.proyecto_final.ms_auth.infrastructure.adapter.in.rest.dto.response.LoginResponseDto;
import com.proyecto_final.ms_auth.infrastructure.adapter.in.rest.dto.response.UserResponseDto;
import com.proyecto_final.ms_auth.infrastructure.adapter.in.rest.mapper.AuthRestMapper;
import io.reactivex.rxjava3.core.Single;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@RequiredArgsConstructor
public class AuthController {

    private final RegisterUserUseCase registerUserUseCase;
    private final LoginUseCase loginUseCase;
    private final AuthRestMapper authRestMapper;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public Single<UserResponseDto> register(@Valid @RequestBody RegisterUserRequestDto request) {
        return registerUserUseCase.register(authRestMapper.toRegisterDto(request))
                .map(authRestMapper::toResponse);
    }

    @PostMapping("/login")
    public Single<LoginResponseDto> login(@Valid @RequestBody LoginRequestDto request) {
        return loginUseCase.login(authRestMapper.toLoginDto(request))
                .map(authRestMapper::toResponse);
    }
}
