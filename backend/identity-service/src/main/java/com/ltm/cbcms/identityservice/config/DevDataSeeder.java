package com.ltm.cbcms.identityservice.config;

import com.ltm.cbcms.identityservice.entity.AppUser;
import com.ltm.cbcms.identityservice.entity.CorporateUser;
import com.ltm.cbcms.identityservice.entity.UserRoleAssignment;
import com.ltm.cbcms.identityservice.repository.AppUserRepository;
import com.ltm.cbcms.identityservice.repository.CorporateUserRepository;
import com.ltm.cbcms.identityservice.repository.UserRoleAssignmentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;

@Component
@ConditionalOnProperty(name = "app.seed.enabled", havingValue = "true")
@RequiredArgsConstructor
public class DevDataSeeder implements CommandLineRunner {
    private final AppUserRepository userRepo;
    private final CorporateUserRepository corporateUserRepo;
    private final UserRoleAssignmentRepository roleRepo;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.password}")
    private String seedPassword;

    @Override
    @Transactional
    public void run(String... args) {
        System.out.println(">>> DevDataSeeder running");
        if (userRepo.existsByEmail("admin@cbcms.local")) return;   // already seeded

        AppUser admin = createUser("admin@cbcms.local", "Platform Admin", "BANK");
        assignRole(admin.getId(), null, "PLATFORM_ADMIN");

        AppUser maker = createUser("maker@cbcms.local", "Asha Maker", "CORPORATE");
        CorporateUser membership = new CorporateUser();
        membership.setCorporateId("CORP-001");
        membership.setUserId(maker.getId());
        membership.setMembershipStatus("ACTIVE");
        corporateUserRepo.save(membership);
        assignRole(maker.getId(), "CORP-001", "PAYMENT_MAKER");
    }

    private AppUser createUser(String email, String name, String type) {
        AppUser u = new AppUser();
        u.setEmail(email);
        u.setFullName(name);
        u.setUserType(type);
        u.setStatus("ACTIVE");
        u.setPasswordHash(passwordEncoder.encode(seedPassword));
        return userRepo.save(u);
    }

    private void assignRole(String userId, String corporateId, String roleCode) {
        UserRoleAssignment a = new UserRoleAssignment();
        a.setUserId(userId);
        a.setCorporateId(corporateId);
        a.setRoleCode(roleCode);
        a.setEffectiveFrom(LocalDate.now());
        roleRepo.save(a);
    }
}
