package com.proyecto_final.ms_auth.domain.model;

import java.time.Instant;
import java.util.Set;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;

@Getter
@Builder(toBuilder = true)
@ToString
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class User {

    @EqualsAndHashCode.Include
    private final String id;

    private final String username;

    private final String passwordHash;

    private final Set<RoleEnum> roles;

    private final boolean isActive;

    private final Instant createdAt;

    private final Instant updatedAt;
}