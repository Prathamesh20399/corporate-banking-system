package com.ltm.cbcms.corporateonboardingservice.repository;

import com.ltm.cbcms.corporateonboardingservice.entity.DocumentMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DocumentMetadataRepository extends JpaRepository<DocumentMetadata, String> {
    List<DocumentMetadata> findByApplicationId(String applicationId);
}
