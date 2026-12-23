package com.ltm.cbcms.corporateonboardingservice.repository;

import com.ltm.cbcms.corporateonboardingservice.entity.ReviewDecision;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReviewDecisionRepository extends JpaRepository<ReviewDecision, String> {
    List<ReviewDecision> findByApplicationIdOrderByDecidedAtAsc(String applicationId);
}