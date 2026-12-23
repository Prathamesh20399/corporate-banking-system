package com.ltm.cbcms.identityservice.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import java.util.List;

public final class AuthDtos {
    private AuthDtos() {}

    public record LoginRequest(@NotBlank @Email String email,
                               @NotBlank String password) {}

    public record LoginResponse(String accessToken, String tokenType, long expiresInSeconds) {}

    public record Membership(String corporateId, String status) {}

    public record RoleGrant(String roleCode, String corporateId) {}

    public record MeResponse(String userId, String email, String fullName, String userType,
                             List<Membership> memberships, List<RoleGrant> roles) {}
}
