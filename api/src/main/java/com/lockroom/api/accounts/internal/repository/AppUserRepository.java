package com.lockroom.api.accounts.internal.repository;

import com.lockroom.api.accounts.internal.entity.AppUser;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.Repository;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;

import java.util.Optional;
import java.util.UUID;

public interface AppUserRepository extends Repository<AppUser, UUID> {

    Optional<AppUser> findById(UUID id);

    boolean existsById(UUID id);

    <S extends AppUser> S save(S entity);

    <S extends AppUser> S saveAndFlush(S entity);

    @Modifying(flushAutomatically = true)
    @Query(value = """
        INSERT INTO app_user (auth_issuer, auth_subject, email, username, display_name)
        VALUES (:issuer, :subject, :email, :username, 'Member')
        ON CONFLICT (auth_issuer, auth_subject) DO NOTHING
        """, nativeQuery = true)
    int insertIfAbsent(@Param("issuer") String issuer, @Param("subject") String subject,
                       @Param("email") String email, @Param("username") String username);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select u from AppUser u where u.authIssuer = :issuer and u.authSubject = :subject")
    Optional<AppUser> findForUpdate(@Param("issuer") String issuer, @Param("subject") String subject);

    Optional<AppUser> findByAuthIssuerAndAuthSubject(String authIssuer, String authSubject);

    @Query(value = "select * from app_user where lower(username) = lower(:username)", nativeQuery = true)

    Optional<AppUser> findByUsernameIgnoreCase(@Param("username") String username);
}
