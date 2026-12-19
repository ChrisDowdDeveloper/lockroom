package com.lockroom.api.insights.internal.repository;

import com.lockroom.api.insights.internal.entity.GameAnalysis;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface GameAnalysisRepository extends Repository<GameAnalysis, UUID> {
    Optional<GameAnalysis> findById(UUID id);
    boolean existsById(UUID id);
    <S extends GameAnalysis> S save(S entity);
    Optional<GameAnalysis> findByGameIdAndInputFingerprintAndReportVersion(UUID gameId, String inputFingerprint, String reportVersion);
}
