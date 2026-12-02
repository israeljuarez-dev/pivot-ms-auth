package com.proyecto_final.ms_auth.infrastructure.config.security;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "auth.jwt")
public record AuthJwtProperties(String secret, Duration expiration) {
}
