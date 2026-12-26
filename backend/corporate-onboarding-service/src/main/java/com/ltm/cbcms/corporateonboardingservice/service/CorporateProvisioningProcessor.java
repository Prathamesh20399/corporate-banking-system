package com.ltm.cbcms.corporateonboardingservice.service;

import com.ltm.cbcms.corporateonboardingservice.entity.CorporateProvisioningOutbox;
import com.ltm.cbcms.corporateonboardingservice.repository.CorporateProvisioningOutboxRepository;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Service
@RequiredArgsConstructor
public class CorporateProvisioningProcessor {

    private static final int MAX_ATTEMPTS = 5;

    private final CorporateProvisioningOutboxRepository outboxRepository;

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public int recoverExpired() {
        return outboxRepository.recoverExpired(Instant.now());
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean claim(String id) {

        Instant now = Instant.now();

        return outboxRepository.claim(
                id,
                now,
                now.plusSeconds(60)
        ) == 1;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markCompleted(String id) {

        CorporateProvisioningOutbox outbox =
                outboxRepository.findById(id).orElseThrow();

        if (!"PROCESSING".equals(outbox.getStatus())) {
            return;
        }

        outbox.setStatus("COMPLETED");
        outbox.setProcessedAt(Instant.now());
        outbox.setNextAttemptAt(null);
        outbox.setLastError(null);
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void markFailed(
            String id,
            Exception exception,
            boolean retryable) {

        CorporateProvisioningOutbox outbox =
                outboxRepository.findById(id).orElseThrow();

        if (!"PROCESSING".equals(outbox.getStatus())) {
            return;
        }

        String message = exception.getMessage();

        if (message == null) {
            message = exception.getClass().getSimpleName();
        }

        outbox.setLastError(
                message.substring(0, Math.min(message.length(), 500))
        );

        int attempts = outbox.getAttemptCount();

        if (!retryable || attempts >= MAX_ATTEMPTS) {
            outbox.setStatus("FAILED");
            outbox.setNextAttemptAt(null);
            return;
        }

        long delay = Math.min(
                30L * (1L << (attempts - 1)),
                900L
        );

        outbox.setStatus("PENDING");
        outbox.setNextAttemptAt(
                Instant.now().plusSeconds(delay)
        );
    }
}