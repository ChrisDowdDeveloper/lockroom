package com.lockroom.api.odds.internal.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.util.Map;
import java.util.UUID;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

@Entity
@Table(name = "sportsbook")
public class Sportsbook {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "code", nullable = false, columnDefinition = "text")
    private String code;

    @Column(name = "name", nullable = false, columnDefinition = "text")
    private String name;

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "provider_keys", nullable = false, columnDefinition = "jsonb")
    private Map<String, Object> providerKeys;

    @Column(name = "active", nullable = false)
    private Boolean active;

    protected Sportsbook() {}

    public Sportsbook(String code,
            String name,
            Map<String, Object> providerKeys,
            Boolean active) {
        this.code = code;
        this.name = name;
        this.providerKeys = providerKeys;
        this.active = active;
    }

    public UUID getId() { return id; }

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public Map<String, Object> getProviderKeys() { return providerKeys; }
    public void setProviderKeys(Map<String, Object> providerKeys) { this.providerKeys = providerKeys; }

    public Boolean getActive() { return active; }
    public void setActive(Boolean active) { this.active = active; }

}
