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
        ensureUser("admin@cbcms.local",     "Platform Admin",          "BANK",      null,       "PLATFORM_ADMIN");
        ensureUser("maker@cbcms.local",     "Asha Maker",              "CORPORATE", "CORP-001", "PAYMENT_MAKER");
        ensureUser("corpadmin@cbcms.local", "Corporate Admin Tester",  "CORPORATE", null,       "CORPORATE_ADMIN");
        ensureUser("officer@cbcms.local",   "Onboarding Officer",      "BANK",      null,       "BANK_ONBOARDING_OFFICER");
    }

    private void ensureUser(String email, String name, String type, String corporateId, String roleCode) {
        if (userRepo.existsByEmail(email)) return;

        AppUser u = new AppUser();
        u.setEmail(email);
        u.setFullName(name);
        u.setUserType(type);
        u.setStatus("ACTIVE");
        u.setPasswordHash(passwordEncoder.encode(seedPassword));
        u = userRepo.save(u);

        if (corporateId != null) {
            CorporateUser m = new CorporateUser();
            m.setCorporateId(corporateId);
            m.setUserId(u.getId());
            m.setMembershipStatus("ACTIVE");
            corporateUserRepo.save(m);
        }

        UserRoleAssignment a = new UserRoleAssignment();
        a.setUserId(u.getId());
        a.setCorporateId(corporateId);
        a.setRoleCode(roleCode);
        a.setEffectiveFrom(LocalDate.now());
        roleRepo.save(a);
    }
}