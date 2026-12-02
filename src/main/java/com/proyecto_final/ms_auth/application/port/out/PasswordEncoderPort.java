package com.proyecto_final.ms_auth.application.port.out;

/**
 * Oculta el algoritmo de hashing de contraseñas (BCrypt en infraestructura) detrás
 * de un puerto propio, para que el dominio y la aplicación no dependan de Spring Security.
 */
public interface PasswordEncoderPort {

    String encode(String rawPassword);

    boolean matches(String rawPassword, String encodedPassword);
}
