package com.ltm.cbcms.corporatedirectoryservice.dto;

public record CorporateResponse(
        String id,
        String legalName,
        String registrationRef,
        String countryCode,
        String status
) {
}