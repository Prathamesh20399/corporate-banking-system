package com.ltm.cbcms.corporateonboardingservice.service;

import com.ltm.cbcms.corporateonboardingservice.client.CorporateDirectoryClient;
import com.ltm.cbcms.corporateonboardingservice.dto.CorporateProvisioningRequest;

import lombok.RequiredArgsConstructor;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.cloud.client.circuitbreaker.CircuitBreakerFactory;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CorporateDirectoryProvisioningService {

    private final CorporateDirectoryClient directoryClient;

    private final CircuitBreakerFactory<?, ?> circuitBreakerFactory;

    @Value("${internal.service.token}")
    private String internalToken;

    public void provision(CorporateProvisioningRequest request) {

        circuitBreakerFactory.create("corporateDirectory").run(
                () -> {
                    directoryClient.provisionCorporate(
                            internalToken,
                            request
                    );

                    return null;
                }
        );
    }
}