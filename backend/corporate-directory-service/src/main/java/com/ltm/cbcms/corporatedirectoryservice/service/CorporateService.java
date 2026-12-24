package com.ltm.cbcms.corporatedirectoryservice.service;

import com.ltm.cbcms.corporatedirectoryservice.dto.CorporateProvisioningRequest;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;
import com.ltm.cbcms.corporatedirectoryservice.dto.CorporateResponse;
import com.ltm.cbcms.corporatedirectoryservice.entity.Corporate;
import com.ltm.cbcms.corporatedirectoryservice.repository.CorporateRepository;

import lombok.RequiredArgsConstructor;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CorporateService {

    private final CorporateRepository corporateRepository;

    @Transactional(readOnly = true)
    public List<CorporateResponse> getActiveCorporates() {

        return corporateRepository.findByStatus("ACTIVE")
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @Transactional(readOnly = true)
    public CorporateResponse getCorporateById(String id) {

        Corporate corporate = corporateRepository.findById(id)
                .orElseThrow(() ->
                        new CorporateNotFoundException("Corporate not found"));

        return toResponse(corporate);
    }

    private CorporateResponse toResponse(Corporate corporate) {

        return new CorporateResponse(
                corporate.getId(),
                corporate.getLegalName(),
                corporate.getRegistrationRef(),
                corporate.getCountryCode(),
                corporate.getStatus()
        );
    }

    @Transactional
    public CorporateResponse provisionCorporate(
            CorporateProvisioningRequest request) {

        return corporateRepository.findById(request.corporateId())
                .map(existing -> {

                    if (!existing.getLegalName().equals(request.legalName())
                            || !existing.getRegistrationRef().equals(request.registrationRef())
                            || !existing.getCountryCode().equals(request.countryCode())) {

                        throw new ResponseStatusException(
                                HttpStatus.CONFLICT,
                                "Corporate already exists with different details"
                        );
                    }

                    return toResponse(existing);
                })
                .orElseGet(() -> {

                    Corporate corporate = new Corporate();

                    corporate.setId(request.corporateId());
                    corporate.setLegalName(request.legalName());
                    corporate.setRegistrationRef(request.registrationRef());
                    corporate.setCountryCode(request.countryCode());

                    corporate.setStatus("PENDING_ACTIVATION");

                    Corporate saved =
                            corporateRepository.saveAndFlush(corporate);

                    return toResponse(saved);
                });
    }
}