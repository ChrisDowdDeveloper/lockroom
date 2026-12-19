package com.lockroom.api.challenges.internal.repository;

import com.lockroom.api.challenges.internal.entity.Challenge;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChallengeRepository extends Repository<Challenge, UUID> {
    Optional<Challenge> findById(UUID id);

    boolean existsById(UUID id);

    <S extends Challenge> S save(S entity);

    List<Challenge> findByGroupSeasonIdOrderByCreatedAtDesc(UUID groupSeasonId, Pageable pageable);
}
