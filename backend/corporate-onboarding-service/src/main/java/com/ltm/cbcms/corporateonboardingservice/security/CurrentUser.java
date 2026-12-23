package com.ltm.cbcms.corporateonboardingservice.security;

import java.util.Arrays;
import java.util.Set;
import java.util.stream.Collectors;

/** The caller, as identified by the headers the gateway sets after validating the JWT. */
public record CurrentUser(String userId, Set<String> roles) {

    public static CurrentUser from(String userId, String rolesHeader) {
        Set<String> roles = (rolesHeader == null || rolesHeader.isBlank()) ? Set.of()
                : Arrays.stream(rolesHeader.split(","))
                .map(String::trim).filter(s -> !s.isEmpty())
                .collect(Collectors.toUnmodifiableSet());
        return new CurrentUser(userId, roles);
    }

    public boolean hasRole(String role) { return roles.contains(role); }
}