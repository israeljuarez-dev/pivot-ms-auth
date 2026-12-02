package com.proyecto_final.ms_auth.application.port.out;

import com.proyecto_final.ms_auth.domain.model.User;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;

public interface UserRepositoryPort {

    Single<User> save(User user);

    Maybe<User> findActiveByUsername(String username);

    Single<Boolean> existsActiveByUsername(String username);
}
