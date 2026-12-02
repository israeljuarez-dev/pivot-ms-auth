package com.proyecto_final.ms_auth.infrastructure.adapter.out.security;

import com.proyecto_final.ms_auth.application.port.out.TokenProviderPort;
import com.proyecto_final.ms_auth.domain.model.User;
import com.proyecto_final.ms_auth.infrastructure.config.security.AuthJwtProperties;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;
import java.util.stream.Collectors;
import javax.crypto.SecretKey;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class JwtTokenProviderAdapter implements TokenProviderPort {

    private static final String ROLES_CLAIM = "roles";

    private final AuthJwtProperties authJwtProperties;

    @Override
    public String generateToken(User user) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(authJwtProperties.expiration());
        List<String> roleNames = user.getRoles().stream().map(Enum::name).collect(Collectors.toList());

        return Jwts.builder()
                .subject(user.getUsername())
                .claim(ROLES_CLAIM, roleNames)
                .issuedAt(java.util.Date.from(now))
                .expiration(java.util.Date.from(expiresAt))
                .signWith(signingKey())
                .compact();
    }

    @Override
    public Instant resolveExpiration(String token) {
        Claims claims = Jwts.parser().verifyWith(signingKey()).build().parseSignedClaims(token).getPayload();
        return claims.getExpiration().toInstant();
    }

    private SecretKey signingKey() {
        return Keys.hmacShaKeyFor(authJwtProperties.secret().getBytes(StandardCharsets.UTF_8));
    }
}
