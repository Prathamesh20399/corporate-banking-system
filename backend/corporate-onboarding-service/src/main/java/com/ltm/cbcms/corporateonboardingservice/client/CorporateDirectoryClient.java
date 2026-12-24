package com.ltm.cbcms.corporateonboardingservice.client;


import com.ltm.cbcms.corporateonboardingservice.dto.CorporateProvisioningRequest;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;

@FeignClient(name = "corporate-directory-service")
public interface CorporateDirectoryClient {

    @PostMapping("/internal/v1/corporates/provision")
    void provisionCorporate(
            @RequestHeader("X-Internal-Service-Token")
            String internalToken,
            @RequestBody CorporateProvisioningRequest request
    );
}