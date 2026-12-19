package com.lockroom.api.picks.internal.repository;

import com.lockroom.api.picks.internal.entity.SuperBowlGradeRevision;
import com.lockroom.api.picks.internal.entity.SuperBowlGradeRevisionId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface SuperBowlGradeRevisionRepository extends Repository<SuperBowlGradeRevision, SuperBowlGradeRevisionId> {
    Optional<SuperBowlGradeRevision> findById(SuperBowlGradeRevisionId id);
    boolean existsById(SuperBowlGradeRevisionId id);
    List<SuperBowlGradeRevision> findByPickIdOrderByResultRevisionDesc(UUID pickId, Pageable pageable);
}
