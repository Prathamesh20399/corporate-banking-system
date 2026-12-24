package com.ltm.cbcms.corporatedirectoryservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CorporateProvisioningRequest(

        @NotBlank
        @Size(max = 64)
        String corporateId,

        @NotBlank
        @Size(max = 200)
        String legalName,

        @NotBlank
        @Size(max = 64)
        String registrationRef,

        @NotBlank
        @Size(min = 2, max = 2)
        String countryCode
) {
}