package com.ltm.cbcms.identityservice.service;


import com.ltm.cbcms.identityservice.dtos.AuthDtos.*;
import com.ltm.cbcms.identityservice.entity.AppUser;
import com.ltm.cbcms.identityservice.repository.AppUserRepository;
import com.ltm.cbcms.identityservice.repository.CorporateUserRepository;
import com.ltm.cbcms.identityservice.repository.UserRoleAssignmentRepository;
import com.ltm.cbcms.identityservice.security.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthService {
    private final AppUserRepository userRepo;
    private final CorporateUserRepository corporateUserRepo;
    private final UserRoleAssignmentRepository roleRepo;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    @Transactional(readOnly = true)
    public LoginResponse login(LoginRequest req) {
        AppUser user = userRepo.findByEmail(req.email())
                .orElseThrow(() -> new BadCredentialsException("Invalid email or password"));
        if (!passwordEncoder.matches(req.password(), user.getPasswordHash())
                || !"ACTIVE".equals(user.getStatus())) {
            // Same message for every failure so attackers can't probe which emails exist
            throw new BadCredentialsException("Invalid email or password");
        }
        List<String> roles = activeRoles(user.getId()).stream()
                .map(RoleGrant::roleCode).distinct().toList();
        return new LoginResponse(jwtService.generateToken(user, roles), "Bearer",
                jwtService.getExpirationSeconds());
    }

    @Transactional(readOnly = true)
    public MeResponse me(String userId) {
        AppUser user = userRepo.findById(userId)
                .orElseThrow(() -> new BadCredentialsException("User not found"));
        List<Membership> memberships = corporateUserRepo.findByUserId(userId).stream()
                .map(m -> new Membership(m.getCorporateId(), m.getMembershipStatus())).toList();
        return new MeResponse(user.getId(), user.getEmail(), user.getFullName(),
                user.getUserType(), memberships, activeRoles(userId));
    }

    private List<RoleGrant> activeRoles(String userId) {
        LocalDate today = LocalDate.now();
        return roleRepo.findByUserId(userId).stream()
                .filter(a -> a.isActiveOn(today))
                .map(a -> new RoleGrant(a.getRoleCode(), a.getCorporateId())).toList();
    }
}