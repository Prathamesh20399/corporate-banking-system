package com.ltm.cbcms.corporatedirectoryservice.controller.internal;

import com.ltm.cbcms.corporatedirectoryservice.dto.CorporateProvisioningRequest;
import com.ltm.cbcms.corporatedirectoryservice.dto.CorporateResponse;
import com.ltm.cbcms.corporatedirectoryservice.service.CorporateService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/internal/v1/corporates")
@RequiredArgsConstructor
public class CorporateProvisioningController {

    private final CorporateService corporateService;

    @PostMapping("/provision")
    @ResponseStatus(HttpStatus.CREATED)
    public CorporateResponse provision(
            @Valid @RequestBody CorporateProvisioningRequest request) {

        return corporateService.provisionCorporate(request);
    }
}