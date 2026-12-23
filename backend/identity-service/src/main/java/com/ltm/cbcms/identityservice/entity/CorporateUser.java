package com.ltm.cbcms.identityservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "corporate_user")
@Getter @Setter @NoArgsConstructor
public class CorporateUser {
    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "corporate_id", nullable = false, length = 64)
    private String corporateId;

    @Column(name = "user_id", nullable = false, length = 36)
    private String userId;

    @Column(name = "membership_status", nullable = false, length = 20)
    private String membershipStatus;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @PrePersist
    void onCreate() {
        if (id == null) id = UUID.randomUUID().toString();
        createdAt = Instant.now();
    }
}