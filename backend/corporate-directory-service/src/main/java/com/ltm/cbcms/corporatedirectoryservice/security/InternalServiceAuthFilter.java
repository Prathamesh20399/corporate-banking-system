package com.ltm.cbcms.corporatedirectoryservice.security;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

@Component
public class InternalServiceAuthFilter extends OncePerRequestFilter {

    private final String internalToken;

    public InternalServiceAuthFilter(
            @Value("${internal.service.token}") String internalToken) {

        if (internalToken.isBlank()) {
            throw new IllegalStateException(
                    "Internal service token must be configured");
        }

        this.internalToken = internalToken;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return !request.getRequestURI()
                .startsWith("/internal/");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain chain)
            throws ServletException, IOException {

        String suppliedToken =
                request.getHeader("X-Internal-Service-Token");

        boolean valid = suppliedToken != null &&
                MessageDigest.isEqual(
                        internalToken.getBytes(StandardCharsets.UTF_8),
                        suppliedToken.getBytes(StandardCharsets.UTF_8)
                );

        if (!valid) {
            response.sendError(
                    HttpServletResponse.SC_UNAUTHORIZED,
                    "Unauthorized internal request"
            );
            return;
        }

        chain.doFilter(request, response);
    }
}