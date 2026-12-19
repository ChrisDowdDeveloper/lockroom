package com.lockroom.api.challenges.internal.repository;

import com.lockroom.api.challenges.internal.entity.ChallengeGradeRevision;
import com.lockroom.api.challenges.internal.entity.ChallengeGradeRevisionId;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ChallengeGradeRevisionRepository extends Repository<ChallengeGradeRevision, ChallengeGradeRevisionId> {
    Optional<ChallengeGradeRevision> findById(ChallengeGradeRevisionId id);

    boolean existsById(ChallengeGradeRevisionId id);

    List<ChallengeGradeRevisionId> findByChallengeIdOrderByMarketResultRevisionDesc(UUID challengeId, Pageable pageable);
}
