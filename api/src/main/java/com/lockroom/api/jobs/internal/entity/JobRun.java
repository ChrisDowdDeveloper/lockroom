package com.lockroom.api.jobs.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "job_run")
public class JobRun {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "job_name", nullable = false, columnDefinition = "text")
    private String jobName;

    @Column(name = "scheduled_for", nullable = false, columnDefinition = "timestamptz")
    private Instant scheduledFor;

    @Enumerated(EnumType.STRING)
    @JdbcTypeCode(SqlTypes.VARCHAR)
    @Column(name = "state", nullable = false, columnDefinition = "text")
    private State state;

    @Column(name = "started_at", nullable = true, columnDefinition = "timestamptz")
    private Instant startedAt;

    @Column(name = "finished_at", nullable = true, columnDefinition = "timestamptz")
    private Instant finishedAt;

    @Column(name = "lease_until", nullable = true, columnDefinition = "timestamptz")
    private Instant leaseUntil;

    @Column(name = "attempt_count", nullable = false)
    private Integer attemptCount;

    @Column(name = "error_code", nullable = true, columnDefinition = "text")
    private String errorCode;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "metrics", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> metrics;

    protected JobRun() {}

    public JobRun(String jobName,
            Instant scheduledFor,
            State state,
            Integer attemptCount,
            Map<String, Object> metrics) {
        this.jobName = jobName;
        this.scheduledFor = scheduledFor;
        this.state = state;
        this.attemptCount = attemptCount;
        this.metrics = metrics;
    }

    public UUID getId() { return id; }

    public String getJobName() { return jobName; }
    public void setJobName(String jobName) { this.jobName = jobName; }

    public Instant getScheduledFor() { return scheduledFor; }
    public void setScheduledFor(Instant scheduledFor) { this.scheduledFor = scheduledFor; }

    public State getState() { return state; }
    public void setState(State state) { this.state = state; }

    public Instant getStartedAt() { return startedAt; }
    public void setStartedAt(Instant startedAt) { this.startedAt = startedAt; }

    public Instant getFinishedAt() { return finishedAt; }
    public void setFinishedAt(Instant finishedAt) { this.finishedAt = finishedAt; }

    public Instant getLeaseUntil() { return leaseUntil; }
    public void setLeaseUntil(Instant leaseUntil) { this.leaseUntil = leaseUntil; }

    public Integer getAttemptCount() { return attemptCount; }
    public void setAttemptCount(Integer attemptCount) { this.attemptCount = attemptCount; }

    public String getErrorCode() { return errorCode; }
    public void setErrorCode(String errorCode) { this.errorCode = errorCode; }

    public Map<String, Object> getMetrics() { return metrics; }
    public void setMetrics(Map<String, Object> metrics) { this.metrics = metrics; }

    public enum State {
        RUNNING, SUCCEEDED, FAILED
    }

}
