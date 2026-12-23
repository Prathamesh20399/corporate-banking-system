package com.ltm.cbcms.corporateonboardingservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "onboarding_application")
@Getter @Setter @NoArgsConstructor
public class OnboardingApplication {
    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "corporate_id", nullable = false, unique = true, length = 64)
    private String corporateId;

    @Column(name = "applicant_user_id", nullable = false, length = 36)
    private String applicantUserId;

    @Column(name = "legal_name", nullable = false, length = 200)
    private String legalName;

    @Column(name = "registration_number", nullable = false, length = 64)
    private String registrationNumber;

    @Column(name = "entity_type", nullable = false, length = 40)
    private String entityType;

    @Column(name = "incorporation_date")
    private LocalDate incorporationDate;

    @Column(name = "registered_address", nullable = false, length = 500)
    private String registeredAddress;

    @Column(name = "operating_address", length = 500)
    private String operatingAddress;

    @Column(length = 100)
    private String industry;

    @Column(name = "tax_identifier", length = 64)
    private String taxIdentifier;

    @Column(name = "country_code", nullable = false, length = 2)
    private String countryCode;

    @Column(name = "application_version", nullable = false)
    private int applicationVersion;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 32)
    private ApplicationStatus status;

    @Column(name = "submitted_by", length = 36)
    private String submittedBy;

    @Column(name = "submitted_at")
    private Instant submittedAt;

    @Column(name = "reviewed_by", length = 36)
    private String reviewedBy;

    @Column(name = "decision_reason", length = 500)
    private String decisionReason;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Version
    private long version;

    @PrePersist
    void onCreate() {
        if (id == null) id = UUID.randomUUID().toString();
        if (applicationVersion == 0) applicationVersion = 1;
        createdAt = updatedAt = Instant.now();
    }

    @PreUpdate
    void onUpdate() { updatedAt = Instant.now(); }
}