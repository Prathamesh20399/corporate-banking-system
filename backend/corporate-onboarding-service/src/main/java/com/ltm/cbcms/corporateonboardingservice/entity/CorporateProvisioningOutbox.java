package com.ltm.cbcms.corporateonboardingservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "corporate_provisioning_outbox")
@Getter
@Setter
@NoArgsConstructor
public class CorporateProvisioningOutbox {

    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "application_id", nullable = false, unique = true)
    private String applicationId;

    @Column(name = "corporate_id", nullable = false)
    private String corporateId;

    @Column(nullable = false)
    private String status = "PENDING";

    @Column(name = "attempt_count", nullable = false)
    private int attemptCount = 0;

    @Column(name = "next_attempt_at")
    private Instant nextAttemptAt;

    @Column(name = "last_error", length = 500)
    private String lastError;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "processed_at")
    private Instant processedAt;

    @PrePersist
    public void onCreate() {
        if (id == null) {
            id = UUID.randomUUID().toString();
        }

        if (createdAt == null) {
            createdAt = Instant.now();
        }
    }
}