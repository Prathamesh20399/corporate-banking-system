package com.ltm.cbcms.corporatedirectoryservice.repository;

import com.ltm.cbcms.corporatedirectoryservice.entity.Corporate;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CorporateRepository
        extends JpaRepository<Corporate, String> {

    List<Corporate> findByStatus(String status);
}