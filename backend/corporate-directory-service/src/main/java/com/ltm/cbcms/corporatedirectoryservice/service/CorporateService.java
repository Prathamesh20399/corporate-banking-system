package com.ltm.cbcms.corporatedirectoryservice.service;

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
}