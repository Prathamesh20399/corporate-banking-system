package com.ltm.cbcms.corporateonboardingservice.repository;

import com.ltm.cbcms.corporateonboardingservice.entity.ApplicationStatus;
import com.ltm.cbcms.corporateonboardingservice.entity.OnboardingApplication;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OnboardingApplicationRepository extends JpaRepository<OnboardingApplication, String> {
    List<OnboardingApplication> findByStatusOrderByCreatedAtAsc(ApplicationStatus status);
    List<OnboardingApplication> findByApplicantUserIdOrderByCreatedAtDesc(String applicantUserId);
    boolean existsByCorporateId(String corporateId);
}
