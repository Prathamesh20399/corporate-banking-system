package com.ltm.cbcms.corporateonboardingservice.dto;

public record CorporateProvisioningRequest(
        String corporateId,
        String legalName,
        String registrationRef,
        String countryCode
) {
}