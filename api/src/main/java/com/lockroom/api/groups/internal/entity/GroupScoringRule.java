package com.lockroom.api.groups.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "group_scoring_rule")
public class GroupScoringRule {
    @Id
    @Column(name = "group_season_id", nullable = false, updatable = false)
    private UUID groupSeasonId;

    @Column(name = "regular_win", nullable = false)
    private Integer regularWin = 1;

    @Column(name = "regular_loss", nullable = false)
    private Integer regularLoss = 0;

    @Column(name = "locks_enabled", nullable = false)
    private Boolean locksEnabled = true;

    @Column(name = "lock_win", nullable = false)
    private Integer lockWin = 2;

    @Column(name = "lock_loss", nullable = false)
    private Integer lockLoss = -1;

    @Column(name = "futures_enabled", nullable = false)
    private Boolean futuresEnabled = true;

    @Column(name = "future_win", nullable = false)
    private Integer futureWin = 3;

    @Column(name = "future_loss", nullable = false)
    private Integer futureLoss = 0;

    @Column(name = "frozen_at", nullable = true, columnDefinition = "timestamptz")
    private Instant frozenAt;

    protected GroupScoringRule() {}

    public GroupScoringRule(UUID groupSeasonId) {
        this.groupSeasonId = groupSeasonId;
    }

    public UUID getGroupSeasonId() { return groupSeasonId; }

    public Integer getRegularWin() { return regularWin; }
    public void setRegularWin(Integer regularWin) { this.regularWin = regularWin; }

    public Integer getRegularLoss() { return regularLoss; }
    public void setRegularLoss(Integer regularLoss) { this.regularLoss = regularLoss; }

    public Boolean getLocksEnabled() { return locksEnabled; }
    public void setLocksEnabled(Boolean locksEnabled) { this.locksEnabled = locksEnabled; }

    public Integer getLockWin() { return lockWin; }
    public void setLockWin(Integer lockWin) { this.lockWin = lockWin; }

    public Integer getLockLoss() { return lockLoss; }
    public void setLockLoss(Integer lockLoss) { this.lockLoss = lockLoss; }

    public Boolean getFuturesEnabled() { return futuresEnabled; }
    public void setFuturesEnabled(Boolean futuresEnabled) { this.futuresEnabled = futuresEnabled; }

    public Integer getFutureWin() { return futureWin; }
    public void setFutureWin(Integer futureWin) { this.futureWin = futureWin; }

    public Integer getFutureLoss() { return futureLoss; }
    public void setFutureLoss(Integer futureLoss) { this.futureLoss = futureLoss; }

    public Instant getFrozenAt() { return frozenAt; }
    public void setFrozenAt(Instant frozenAt) { this.frozenAt = frozenAt; }

}
