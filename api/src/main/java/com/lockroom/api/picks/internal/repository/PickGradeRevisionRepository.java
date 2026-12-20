package com.lockroom.api.picks.internal.repository;

import com.lockroom.api.picks.internal.entity.PickGradeRevision;
import com.lockroom.api.picks.internal.entity.PickGradeRevisionId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface PickGradeRevisionRepository extends Repository<PickGradeRevision, PickGradeRevisionId> {
    Optional<PickGradeRevision> findById(PickGradeRevisionId id);
    boolean existsById(PickGradeRevisionId id);
    List<PickGradeRevision> findByPickIdOrderByResultRevisionDesc(UUID pickId, Pageable pageable);
}
