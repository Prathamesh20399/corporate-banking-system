package com.ltm.cbcms.corporateonboardingservice.service;

import com.ltm.cbcms.corporateonboardingservice.dto.CorporateProvisioningRequest;
import com.ltm.cbcms.corporateonboardingservice.entity.OnboardingApplication;
import com.ltm.cbcms.corporateonboardingservice.repository.CorporateProvisioningOutboxRepository;
import com.ltm.cbcms.corporateonboardingservice.repository.OnboardingApplicationRepository;

import feign.FeignException;
import feign.RetryableException;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class CorporateProvisioningWorker {

    private final CorporateProvisioningOutboxRepository outboxRepository;
    private final OnboardingApplicationRepository applicationRepository;
    private final CorporateDirectoryProvisioningService provisioningService;
    private final CorporateProvisioningProcessor processor;

    @Scheduled(fixedDelayString = "${provisioning.poll-delay-ms:5000}")
    public void processPending() {

        int recovered = processor.recoverExpired();

        if (recovered > 0) {
            log.warn("Recovered {} expired provisioning records", recovered);
        }

        var pending = outboxRepository
                .findTop20ByStatusAndNextAttemptAtLessThanEqualOrderByNextAttemptAtAsc(
                        "PENDING",
                        Instant.now()
                );

        for (var item : pending) {

            if (!processor.claim(item.getId())) {
                continue;
            }

            try {

                OnboardingApplication application =
                        applicationRepository
                                .findById(item.getApplicationId())
                                .orElseThrow();

                CorporateProvisioningRequest request =
                        new CorporateProvisioningRequest(
                                application.getCorporateId(),
                                application.getLegalName(),
                                application.getRegistrationNumber(),
                                application.getCountryCode()
                        );

                provisioningService.provision(request);

                processor.markCompleted(item.getId());

                log.info(
                        "Corporate provisioning completed: {}",
                        application.getCorporateId()
                );

            } catch (Exception exception) {

                boolean retryable = isRetryable(exception);

                processor.markFailed(
                        item.getId(),
                        exception,
                        retryable
                );

                log.error(
                        "Corporate provisioning failed: {}. Retryable: {}",
                        item.getCorporateId(),
                        retryable,
                        exception
                );
            }
        }
    }

    private boolean isRetryable(Exception exception) {

        Throwable cause = exception;

        while (cause != null) {

            if (cause instanceof CallNotPermittedException) {
                return true;
            }

            if (cause instanceof RetryableException) {
                return true;
            }

            if (cause instanceof FeignException feignException) {

                int status = feignException.status();

                return status == 429
                        || status == -1
                        || status >= 500;
            }

            cause = cause.getCause();
        }

        return false;
    }
}