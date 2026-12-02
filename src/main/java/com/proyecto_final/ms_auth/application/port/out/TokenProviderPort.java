package com.proyecto_final.ms_auth.application.port.out;

import com.proyecto_final.ms_auth.domain.model.User;
import java.time.Instant;

public interface TokenProviderPort {

    String generateToken(User user);

    Instant resolveExpiration(String token);
}
