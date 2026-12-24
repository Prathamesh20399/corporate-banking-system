package com.ltm.cbcms.corporateonboardingservice.service;

import com.ltm.cbcms.corporateonboardingservice.dto.OnboardingDtos.*;
import com.ltm.cbcms.corporateonboardingservice.entity.*;
import com.ltm.cbcms.corporateonboardingservice.exception.ApiException;
import com.ltm.cbcms.corporateonboardingservice.repository.CorporateProvisioningOutboxRepository;
import com.ltm.cbcms.corporateonboardingservice.repository.DocumentMetadataRepository;
import com.ltm.cbcms.corporateonboardingservice.repository.OnboardingApplicationRepository;
import com.ltm.cbcms.corporateonboardingservice.repository.ReviewDecisionRepository;
import com.ltm.cbcms.corporateonboardingservice.security.CurrentUser;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OnboardingService {
    private static final String CORPORATE_ADMIN = "CORPORATE_ADMIN";
    private static final String ONBOARDING_OFFICER = "BANK_ONBOARDING_OFFICER";
    private static final Set<ApplicationStatus> EDITABLE =
            EnumSet.of(ApplicationStatus.DRAFT, ApplicationStatus.CLARIFICATION_REQUIRED);

    private final OnboardingApplicationRepository appRepo;
    private final DocumentMetadataRepository docRepo;
    private final ReviewDecisionRepository decisionRepo;
    private final CorporateProvisioningOutboxRepository outboxRepository;

    // ---------- Applicant (Corporate Admin) ----------

    @Transactional
    public ApplicationResponse create(CurrentUser user, ApplicationDetails details) {
        requireRole(user, CORPORATE_ADMIN);
        OnboardingApplication app = new OnboardingApplication();
        app.setCorporateId(newCorporateId());
        app.setApplicantUserId(user.userId());
        app.setStatus(ApplicationStatus.DRAFT);
        apply(app, details);
        return toResponse(appRepo.saveAndFlush(app));
    }

    @Transactional
    public ApplicationResponse update(CurrentUser user, String id, UpdateApplicationRequest req) {
        OnboardingApplication app = loadOwned(user, id);
        requireEditable(app);
        if (app.getVersion() != req.expectedVersion()) {
            throw ApiException.conflict("VERSION_CONFLICT",
                    "Application was modified by someone else. Reload and try again.");
        }
        apply(app, req.details());
        return toResponse(appRepo.saveAndFlush(app));
    }

    @Transactional
    public ApplicationResponse addDocument(CurrentUser user, String id, DocumentRequest req) {
        OnboardingApplication app = loadOwned(user, id);
        requireEditable(app);
        DocumentMetadata doc = new DocumentMetadata();
        doc.setApplicationId(id);
        doc.setDocumentType(req.documentType());
        doc.setFileName(req.fileName());
        doc.setPrivateStorageKey(req.storageKey());
        doc.setChecksum(req.checksum());
        doc.setUploadedBy(user.userId());
        doc.setScanStatus("PENDING");
        docRepo.save(doc);
        return toResponse(app);
    }

    @Transactional
    public ApplicationResponse submit(CurrentUser user, String id) {
        OnboardingApplication app = loadOwned(user, id);
        requireEditable(app);
        if (docRepo.findByApplicationId(id).isEmpty()) {
            throw ApiException.conflict("DOCUMENTS_REQUIRED", "Add at least one document before submitting.");
        }
        // A resubmission after clarification is a new, separately reviewed version
        if (app.getStatus() == ApplicationStatus.CLARIFICATION_REQUIRED) {
            app.setApplicationVersion(app.getApplicationVersion() + 1);
        }
        app.setStatus(ApplicationStatus.SUBMITTED);
        app.setSubmittedBy(user.userId());
        app.setSubmittedAt(Instant.now());
        return toResponse(appRepo.saveAndFlush(app));
    }

    // ---------- Reviewer (Bank Onboarding Officer) ----------

    @Transactional
    public ApplicationResponse decide(CurrentUser user, String id, DecisionRequest req) {
        requireRole(user, ONBOARDING_OFFICER);
        OnboardingApplication app = load(id);
        if (app.getStatus() != ApplicationStatus.SUBMITTED) {
            throw ApiException.conflict("APPLICATION_STATE_CONFLICT",
                    "Only submitted applications can be reviewed.");
        }
        if (app.getApplicantUserId().equals(user.userId())) {
            throw ApiException.forbidden("You cannot review your own application.");
        }

        ApplicationStatus next = switch (req.decision()) {
            case APPROVE -> ApplicationStatus.APPROVED;
            case REJECT -> ApplicationStatus.REJECTED;
            case REQUEST_CLARIFICATION -> ApplicationStatus.CLARIFICATION_REQUIRED;
        };

        ReviewDecision d = new ReviewDecision();
        d.setApplicationId(id);
        d.setApplicationVersion(app.getApplicationVersion());
        d.setReviewerUserId(user.userId());
        d.setDecision(req.decision());
        d.setReason(req.reason());
        d.setChecklist(req.checklist() == null ? null : String.join(",", req.checklist()));
        decisionRepo.save(d);

        app.setStatus(next);
        app.setReviewedBy(user.userId());
        app.setDecisionReason(req.reason());

        if (next == ApplicationStatus.APPROVED) {

            if (!outboxRepository.existsByApplicationId(app.getId())) {

                CorporateProvisioningOutbox outbox =
                        new CorporateProvisioningOutbox();

                outbox.setApplicationId(app.getId());
                outbox.setCorporateId(app.getCorporateId());
                outbox.setStatus("PENDING");
                outbox.setNextAttemptAt(Instant.now());

                outboxRepository.save(outbox);
            }
        }

        return toResponse(appRepo.saveAndFlush(app));
    }

    // ---------- Read ----------

    @Transactional(readOnly = true)
    public ApplicationResponse get(CurrentUser user, String id) {
        OnboardingApplication app = load(id);
        boolean isOwner = app.getApplicantUserId().equals(user.userId());
        if (!isOwner && !user.hasRole(ONBOARDING_OFFICER)) {
            throw ApiException.notFound("Application not found");   // don't reveal it exists
        }
        return toResponse(app);
    }

    @Transactional(readOnly = true)
    public List<ApplicationResponse> list(CurrentUser user, ApplicationStatus status) {
        List<OnboardingApplication> apps;
        if (user.hasRole(ONBOARDING_OFFICER)) {
            apps = appRepo.findByStatusOrderByCreatedAtAsc(status == null ? ApplicationStatus.SUBMITTED : status);
        } else if (user.hasRole(CORPORATE_ADMIN)) {
            apps = appRepo.findByApplicantUserIdOrderByCreatedAtDesc(user.userId());
        } else {
            throw ApiException.forbidden("You are not allowed to view onboarding applications.");
        }
        return apps.stream().map(this::toResponse).toList();
    }

    // ---------- Helpers ----------

    private OnboardingApplication load(String id) {
        return appRepo.findById(id).orElseThrow(() -> ApiException.notFound("Application not found"));
    }

    private OnboardingApplication loadOwned(CurrentUser user, String id) {
        requireRole(user, CORPORATE_ADMIN);
        OnboardingApplication app = load(id);
        if (!app.getApplicantUserId().equals(user.userId())) {
            throw ApiException.notFound("Application not found");
        }
        return app;
    }

    private void requireRole(CurrentUser user, String role) {
        if (!user.hasRole(role)) {
            throw ApiException.forbidden("This action requires role " + role);
        }
    }

    private void requireEditable(OnboardingApplication app) {
        if (!EDITABLE.contains(app.getStatus())) {
            throw ApiException.conflict("APPLICATION_STATE_CONFLICT",
                    "Application cannot be changed in status " + app.getStatus());
        }
    }

    private void apply(OnboardingApplication app, ApplicationDetails d) {
        app.setLegalName(d.legalName());
        app.setRegistrationNumber(d.registrationNumber());
        app.setEntityType(d.entityType());
        app.setIncorporationDate(d.incorporationDate());
        app.setRegisteredAddress(d.registeredAddress());
        app.setOperatingAddress(d.operatingAddress());
        app.setIndustry(d.industry());
        app.setTaxIdentifier(d.taxIdentifier());
        app.setCountryCode(d.countryCode());
    }

    private String newCorporateId() {
        String id;
        do {
            id = "CORP-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        } while (appRepo.existsByCorporateId(id));
        return id;
    }

    private static String mask(String value) {
        if (value == null || value.isBlank()) return null;
        return value.length() <= 4 ? "****" : "****" + value.substring(value.length() - 4);
    }

    private ApplicationResponse toResponse(OnboardingApplication a) {
        var documents = docRepo.findByApplicationId(a.getId()).stream()
                .map(d -> new DocumentResponse(d.getId(), d.getDocumentType(), d.getFileName(),
                        d.getScanStatus(), d.getUploadedAt()))
                .toList();
        var decisions = decisionRepo.findByApplicationIdOrderByDecidedAtAsc(a.getId()).stream()
                .map(d -> new DecisionResponse(d.getDecision().name(), d.getReason(), d.getReviewerUserId(),
                        d.getApplicationVersion(), d.getDecidedAt()))
                .toList();
        return new ApplicationResponse(
                a.getId(), a.getCorporateId(), a.getApplicantUserId(),
                a.getLegalName(), a.getRegistrationNumber(), a.getEntityType(),
                a.getIncorporationDate(), a.getRegisteredAddress(), a.getOperatingAddress(),
                a.getIndustry(), mask(a.getTaxIdentifier()), a.getCountryCode(),
                a.getApplicationVersion(), a.getStatus().name(), a.getSubmittedAt(),
                a.getDecisionReason(), a.getVersion(), documents, decisions);
    }
}