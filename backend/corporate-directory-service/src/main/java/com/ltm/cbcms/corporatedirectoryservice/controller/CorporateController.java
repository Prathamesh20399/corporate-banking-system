package com.ltm.cbcms.corporatedirectoryservice.controller;

import com.ltm.cbcms.corporatedirectoryservice.dto.CorporateResponse;
import com.ltm.cbcms.corporatedirectoryservice.service.CorporateService;

import lombok.RequiredArgsConstructor;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/corporates")
@RequiredArgsConstructor
public class CorporateController {

    private final CorporateService corporateService;

    @GetMapping
    public List<CorporateResponse> getActiveCorporates() {
        return corporateService.getActiveCorporates();
    }

    @GetMapping("/{id}")
    public CorporateResponse getCorporateById(@PathVariable String id) {
        return corporateService.getCorporateById(id);
    }
}