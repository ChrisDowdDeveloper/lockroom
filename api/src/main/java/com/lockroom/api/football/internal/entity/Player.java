package com.lockroom.api.football.internal.entity;

import jakarta.persistence.*;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.util.Map;
import java.util.UUID;

@Entity
@Table(name = "player")
public class Player {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "current_team_id", nullable = true)
    private UUID currentTeamId;

    @Column(name = "full_name", nullable = false, columnDefinition = "text")
    private String fullName;

    @Column(name = "position", nullable = true, columnDefinition = "text")
    private String position;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "provider_keys", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> providerKeys;

    @Column(name = "active", nullable = false)
    private Boolean active;

    protected Player() {}

    public Player(String fullName,
                  Map<String, Object> providerKeys,
                  Boolean active) {
        this.fullName = fullName;
        this.providerKeys = providerKeys;
        this.active = active;
    }

    public UUID getId() { return id; }

    public UUID getCurrentTeamId() { return currentTeamId; }
    public void setCurrentTeamId(UUID currentTeamId) { this.currentTeamId = currentTeamId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getPosition() { return position; }
    public void setPosition(String position) { this.position = position; }

    public Map<String, Object> getProviderKeys() { return providerKeys; }
    public void setProviderKeys(Map<String, Object> providerKeys) { this.providerKeys = providerKeys; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

}
