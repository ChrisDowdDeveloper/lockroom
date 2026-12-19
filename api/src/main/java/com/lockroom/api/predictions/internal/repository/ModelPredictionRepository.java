package com.lockroom.api.predictions.internal.repository;

import com.lockroom.api.predictions.internal.entity.ModelPrediction;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface ModelPredictionRepository extends Repository<ModelPrediction, UUID> {
    Optional<ModelPrediction> findById(UUID id);
    boolean existsById(UUID id);
    List<ModelPrediction> findByOutcomeIdOrderByPredictedAtDesc(UUID outcomeId, Pageable pageable);
}
