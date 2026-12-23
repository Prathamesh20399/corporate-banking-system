package com.ltm.cbcms.identityservice.repository;

import com.ltm.cbcms.identityservice.entity.CorporateUser;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface CorporateUserRepository extends JpaRepository<CorporateUser, String> {
    List<CorporateUser> findByUserId(String userId);
}