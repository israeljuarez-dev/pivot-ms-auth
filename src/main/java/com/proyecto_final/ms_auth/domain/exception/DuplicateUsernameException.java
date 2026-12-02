package com.proyecto_final.ms_auth.domain.exception;

import lombok.Getter;

@Getter
public class DuplicateUsernameException extends RuntimeException {

    private final String username;

    public DuplicateUsernameException(String username) {
        super("Username " + username + " is already taken");
        this.username = username;
    }
}