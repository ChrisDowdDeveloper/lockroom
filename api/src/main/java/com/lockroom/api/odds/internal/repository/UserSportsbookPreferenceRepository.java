package com.lockroom.api.odds.internal.repository;

import com.lockroom.api.odds.internal.entity.UserSportsbookPreference;
import com.lockroom.api.odds.internal.entity.UserSportsbookPreferenceId;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.repository.Repository;

/** Owner-module persistence port. Authorization and transactions belong to services. */
public interface UserSportsbookPreferenceRepository extends Repository<UserSportsbookPreference, UserSportsbookPreferenceId> {
    Optional<UserSportsbookPreference> findById(UserSportsbookPreferenceId id);
    boolean existsById(UserSportsbookPreferenceId id);
    <S extends UserSportsbookPreference> S save(S entity);
    List<UserSportsbookPreference> findByUserId(UUID userId, Pageable pageable);
}
