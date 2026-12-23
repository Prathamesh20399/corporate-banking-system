package com.ltm.cbcms.corporateonboardingservice.controller;

import com.ltm.cbcms.corporateonboardingservice.dto.OnboardingDtos.*;
import com.ltm.cbcms.corporateonboardingservice.entity.ApplicationStatus;
import com.ltm.cbcms.corporateonboardingservice.security.CurrentUser;
import com.ltm.cbcms.corporateonboardingservice.service.OnboardingService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/v1/onboarding/applications")
@RequiredArgsConstructor
public class OnboardingController {
    private static final String USER_HEADER = "X-User-Id";
    private static final String ROLES_HEADER = "X-User-Roles";

    private final OnboardingService service;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ApplicationResponse create(@RequestHeader(USER_HEADER) String userId,
                                      @RequestHeader(value = ROLES_HEADER, defaultValue = "") String roles,
                                      @Valid @RequestBody ApplicationDetails body) {
        return service.create(CurrentUser.from(userId, roles), body);
    }

    @PutMapping("/{id}")
    public ApplicationResponse update(@RequestHeader(USER_HEADER) String userId,
                                      @RequestHeader(value = ROLES_HEADER, defaultValue = "") String roles,
                                      @PathVariable String id,
                                      @Valid @RequestBody UpdateApplicationRequest body) {
        return service.update(CurrentUser.from(userId, roles), id, body);
    }

    @PostMapping("/{id}/documents")
    public ApplicationResponse addDocument(@RequestHeader(USER_HEADER) String userId,
                                           @RequestHeader(value = ROLES_HEADER, defaultValue = "") String roles,
                                           @PathVariable String id,
                                           @Valid @RequestBody DocumentRequest body) {
        return service.addDocument(CurrentUser.from(userId, roles), id, body);
    }

    @PostMapping("/{id}/submit")
    public ApplicationResponse submit(@RequestHeader(USER_HEADER) String userId,
                                      @RequestHeader(value = ROLES_HEADER, defaultValue = "") String roles,
                                      @PathVariable String id) {
        return service.submit(CurrentUser.from(userId, roles), id);
    }

    @PostMapping("/{id}/decisions")
    public ApplicationResponse decide(@RequestHeader(USER_HEADER) String userId,
                                      @RequestHeader(value = ROLES_HEADER, defaultValue = "") String roles,
                                      @PathVariable String id,
                                      @Valid @RequestBody DecisionRequest body) {
        return service.decide(CurrentUser.from(userId, roles), id, body);
    }

    @GetMapping("/{id}")
    public ApplicationResponse get(@RequestHeader(USER_HEADER) String userId,
                                   @RequestHeader(value = ROLES_HEADER, defaultValue = "") String roles,
                                   @PathVariable String id) {
        return service.get(CurrentUser.from(userId, roles), id);
    }

    @GetMapping
    public List<ApplicationResponse> list(@RequestHeader(USER_HEADER) String userId,
                                          @RequestHeader(value = ROLES_HEADER, defaultValue = "") String roles,
                                          @RequestParam(required = false) ApplicationStatus status) {
        return service.list(CurrentUser.from(userId, roles), status);
    }
}