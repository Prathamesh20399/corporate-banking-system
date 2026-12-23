package com.ltm.cbcms.corporateonboardingservice.dto;

import com.ltm.cbcms.corporateonboardingservice.entity.ReviewDecisionType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public final class OnboardingDtos {
    private OnboardingDtos() {}

    public record ApplicationDetails(
            @NotBlank @Size(max = 200) String legalName,
            @NotBlank @Size(max = 64)  String registrationNumber,
            @NotBlank @Size(max = 40)  String entityType,
            @PastOrPresent             LocalDate incorporationDate,
            @NotBlank @Size(max = 500) String registeredAddress,
            @Size(max = 500)           String operatingAddress,
            @Size(max = 100)           String industry,
            @Size(max = 64)            String taxIdentifier,
            @NotBlank @Pattern(regexp = "[A-Z]{2}", message = "must be a 2-letter ISO country code")
            String countryCode) {}

    public record UpdateApplicationRequest(
            @NotNull Long expectedVersion,
            @NotNull @Valid ApplicationDetails details) {}

    public record DocumentRequest(
            @NotBlank @Size(max = 50)  String documentType,
            @NotBlank @Size(max = 255) String fileName,
            @NotBlank @Size(max = 255) String storageKey,
            @Size(max = 128)           String checksum) {}

    public record DecisionRequest(
            @NotNull ReviewDecisionType decision,
            @NotBlank @Size(max = 500) String reason,
            List<String> checklist) {}

    public record DocumentResponse(String id, String documentType, String fileName,
                                   String scanStatus, Instant uploadedAt) {}

    public record DecisionResponse(String decision, String reason, String reviewerUserId,
                                   int applicationVersion, Instant decidedAt) {}

    public record ApplicationResponse(
            String id, String corporateId, String applicantUserId,
            String legalName, String registrationNumber, String entityType,
            LocalDate incorporationDate, String registeredAddress, String operatingAddress,
            String industry, String taxIdentifierMasked, String countryCode,
            int applicationVersion, String status, Instant submittedAt,
            String decisionReason, long version,
            List<DocumentResponse> documents, List<DecisionResponse> decisions) {}
}