package com.ltm.cbcms.identityservice.repository;

import com.ltm.cbcms.identityservice.entity.UserRoleAssignment;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserRoleAssignmentRepository extends JpaRepository<UserRoleAssignment, String> {
    List<UserRoleAssignment> findByUserId(String userId);
}
