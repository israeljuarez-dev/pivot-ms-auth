package com.proyecto_final.ms_auth.application.port.in.use_cases;

import com.proyecto_final.ms_auth.application.port.in.dto.RegisterUserDto;
import com.proyecto_final.ms_auth.domain.model.User;
import io.reactivex.rxjava3.core.Single;

public interface RegisterUserUseCase {
    Single<User> register(RegisterUserDto registerUserDto);
}