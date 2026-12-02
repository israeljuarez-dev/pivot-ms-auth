package com.proyecto_final.ms_auth.infrastructure.adapter.out.persistence.repository;

import com.proyecto_final.ms_auth.application.port.out.UserRepositoryPort;
import com.proyecto_final.ms_auth.domain.model.User;
import com.proyecto_final.ms_auth.infrastructure.adapter.out.persistence.mapper.UserPersistenceMapper;
import io.reactivex.rxjava3.core.Maybe;
import io.reactivex.rxjava3.core.Single;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UserRepositoryAdapter implements UserRepositoryPort {

    private final UserRepository userRepository;
    private final UserPersistenceMapper userPersistenceMapper;

    @Override
    public Single<User> save(User user) {
        return userRepository.save(userPersistenceMapper.toEntity(user)).map(userPersistenceMapper::toDomain);
    }

    @Override
    public Maybe<User> findActiveByUsername(String username) {
        return userRepository.findByUsernameAndIsActiveTrue(username).map(userPersistenceMapper::toDomain);
    }

    @Override
    public Single<Boolean> existsActiveByUsername(String username) {
        return userRepository.existsByUsernameAndIsActiveTrue(username);
    }
}