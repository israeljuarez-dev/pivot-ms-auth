package com.proyecto_final.ms_auth.domain.exception;


/**
 * Se lanza tanto si el usuario no existe como si la contraseña no coincide:
 * nunca se revela cuál de las dos condiciones falló.
 */
public class InvalidCredentialsException extends RuntimeException {

    public InvalidCredentialsException() {
        super("Invalid username or password");
    }
}
