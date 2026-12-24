package com.ltm.cbcms.corporateonboardingservice.repository;

import com.ltm.cbcms.corporateonboardingservice.entity.CorporateProvisioningOutbox;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CorporateProvisioningOutboxRepository
        extends JpaRepository<CorporateProvisioningOutbox, String> {

    boolean existsByApplicationId(String applicationId);

    List<CorporateProvisioningOutbox> findByStatus(String status);
}