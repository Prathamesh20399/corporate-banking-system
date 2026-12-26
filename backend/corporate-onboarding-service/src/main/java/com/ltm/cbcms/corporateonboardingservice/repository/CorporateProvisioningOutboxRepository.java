package com.ltm.cbcms.corporateonboardingservice.repository;

import com.ltm.cbcms.corporateonboardingservice.entity.CorporateProvisioningOutbox;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface CorporateProvisioningOutboxRepository
        extends JpaRepository<CorporateProvisioningOutbox, String> {

    boolean existsByApplicationId(String applicationId);

    List<CorporateProvisioningOutbox> findByStatus(String status);

    List<CorporateProvisioningOutbox>
    findTop20ByStatusAndNextAttemptAtLessThanEqualOrderByNextAttemptAtAsc(
            String status,
            Instant now
    );

    @Modifying
    @Query("""
        UPDATE CorporateProvisioningOutbox o
        SET o.status = 'PROCESSING',
            o.attemptCount = o.attemptCount + 1
        WHERE o.id = :id
          AND o.status = 'PENDING'
          AND o.nextAttemptAt <= :now
        """)
    int claim(
            @Param("id") String id,
            @Param("now") Instant now
    );

    @Modifying
    @Query("""
    UPDATE CorporateProvisioningOutbox o
    SET o.status = 'PROCESSING',
        o.attemptCount = o.attemptCount + 1,
        o.nextAttemptAt = :leaseUntil
    WHERE o.id = :id
      AND o.status = 'PENDING'
      AND o.nextAttemptAt <= :now
    """)
    int claim(
            @Param("id") String id,
            @Param("now") Instant now,
            @Param("leaseUntil") Instant leaseUntil
    );

    @Modifying
    @Query("""
    UPDATE CorporateProvisioningOutbox o
    SET o.status = 'PENDING',
        o.nextAttemptAt = :now
    WHERE o.status = 'PROCESSING'
      AND o.nextAttemptAt <= :now
    """)
    int recoverExpired(
            @Param("now") Instant now
    );
}