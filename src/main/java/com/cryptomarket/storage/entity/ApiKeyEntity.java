package com.cryptomarket.storage.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "api_keys")
public class ApiKeyEntity {

    @Id
    @Column(name = "key_id", length = 32)
    private String keyId;

    @Column(name = "secret_hash", nullable = false, length = 64)
    private String secretHash;

    @Column(name = "plan", nullable = false, length = 10)
    private String plan;

    @Column(name = "enabled", nullable = false)
    private boolean enabled;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    protected ApiKeyEntity() {
    }

    public ApiKeyEntity(String keyId, String secretHash, String plan,
                         boolean enabled, Instant createdAt) {
        this.keyId = keyId;
        this.secretHash = secretHash;
        this.plan = plan;
        this.enabled = enabled;
        this.createdAt = createdAt;
    }

    public String getKeyId() { return keyId; }
    public String getSecretHash() { return secretHash; }
    public String getPlan() { return plan; }
    public boolean isEnabled() { return enabled; }
    public Instant getCreatedAt() { return createdAt; }
}
