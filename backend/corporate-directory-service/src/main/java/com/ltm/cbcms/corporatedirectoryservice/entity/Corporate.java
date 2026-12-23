package com.ltm.cbcms.corporatedirectoryservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;

@Entity
@Table(name = "corporate")
@Getter
@Setter
@NoArgsConstructor
public class Corporate {

    @Id
    @Column(length = 64)
    private String id;

    @Column(name = "legal_name", nullable = false)
    private String legalName;

    @Column(name = "registration_ref", nullable = false)
    private String registrationRef;

    @Column(name = "country_code", nullable = false)
    private String countryCode;

    @Column(nullable = false)
    private String status;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private Long version;

    @PrePersist
    public void onCreate() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    public void onUpdate() {
        updatedAt = Instant.now();
    }
}