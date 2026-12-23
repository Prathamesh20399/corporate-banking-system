package com.ltm.cbcms.corporateonboardingservice.entity;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "onboarding_review_decision")
@Getter @Setter @NoArgsConstructor
public class ReviewDecision {
    @Id
    @Column(length = 36)
    private String id;

    @Column(name = "application_id", nullable = false, length = 36)
    private String applicationId;

    @Column(name = "application_version", nullable = false)
    private int applicationVersion;

    @Column(name = "reviewer_user_id", nullable = false, length = 36)
    private String reviewerUserId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ReviewDecisionType decision;

    @Column(nullable = false, length = 500)
    private String reason;

    @Column(length = 1000)
    private String checklist;

    @Column(name = "decided_at", nullable = false, updatable = false)
    private Instant decidedAt;

    @PrePersist
    void onCreate() {
        if (id == null) id = UUID.randomUUID().toString();
        decidedAt = Instant.now();
    }
}
