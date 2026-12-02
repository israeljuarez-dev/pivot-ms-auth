package com.proyecto_final.ms_auth.infrastructure.adapter.out.persistence.repository;

import com.proyecto_final.ms_auth.infrastructure.adapter.out.persistence.entity.UserEntity;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import org.springframework.data.repository.reactive.RxJava3CrudRepository;

public interface UserRepository extends RxJava3CrudRepository<UserEntity, String> {

    Maybe<UserEntity> findByUsernameAndIsActiveTrue(String username);

    Single<Boolean> existsByUsernameAndIsActiveTrue(String username);
}
