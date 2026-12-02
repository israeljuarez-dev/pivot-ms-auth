package com.proyecto_final.ms_auth.application.port.in.use_cases;

import com.proyecto_final.ms_auth.application.port.in.dto.LoginDto;
import com.proyecto_final.ms_auth.application.port.in.dto.LoginResultDto;
import io.reactivex.rxjava3.core.Single;

public interface LoginUseCase {
    Single<LoginResultDto> login(LoginDto loginDto);
}
