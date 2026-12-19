package com.lockroom.api.groups.internal.repository;

import com.lockroom.api.groups.internal.entity.GroupScoringRule;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface GroupScoringRuleRepository extends Repository<GroupScoringRule, UUID> {
    Optional<GroupScoringRule> findById(UUID id);
    boolean existsById(UUID id);
    <S extends GroupScoringRule> S save(S entity);
}
