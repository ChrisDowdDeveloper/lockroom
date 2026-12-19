package com.lockroom.api.accounts.internal.repository;

import com.lockroom.api.accounts.internal.entity.AppUser;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface AppUserRepository extends Repository<AppUser, UUID> {

    Optional<AppUser> findById(UUID id);

    boolean existsById(UUID id);

    <S extends AppUser> S save(S entity);

    Optional<AppUser> findByAuthIssuerAndAuthSubject(String authIssuer, String authSubject);

    @Query(value = "select * from app_user where lower(username) = lower(:username)", nativeQuery = true)

    Optional<AppUser> findByUsernameIgnoreCase(@Param("username") String username);
}
