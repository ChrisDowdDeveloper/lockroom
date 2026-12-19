package com.lockroom.api.football.internal.repository;

import com.lockroom.api.football.internal.entity.InjuryReport;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface InjuryReportRepository extends Repository<InjuryReport, UUID> {
    Optional<InjuryReport> findById(UUID id);
    boolean existsById(UUID id);
    List<InjuryReport> findByPlayerIdOrderByReportedAtDesc(UUID playerId, Pageable pageable);
}
