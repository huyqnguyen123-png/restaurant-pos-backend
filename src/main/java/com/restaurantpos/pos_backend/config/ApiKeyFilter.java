package com.restaurantpos.pos_backend.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;

// Every /api/** request must carry the shared secret in the X-API-Key header.
// The POS app stores it in Settings; the website backend reads it from its
// own POS_API_KEY environment variable.
//
// If POS_API_KEY is not set, requests are let through (with a warning in the
// log) so the app and website can be updated first, before the key is
// switched on in Railway.
@Component
@Slf4j
public class ApiKeyFilter extends OncePerRequestFilter {

    public static final String HEADER_NAME = "X-API-Key";

    private final byte[] expectedKey;

    public ApiKeyFilter(@Value("${POS_API_KEY:}") String apiKey) {
        this.expectedKey = apiKey.isBlank() ? null : apiKey.getBytes(StandardCharsets.UTF_8);
        if (expectedKey == null) {
            log.warn("POS_API_KEY is not set - the API is NOT protected. Set it in Railway to require an API key.");
        }
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        return expectedKey == null
                || !request.getRequestURI().startsWith("/api/")
                || "OPTIONS".equalsIgnoreCase(request.getMethod());
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {
        String provided = request.getHeader(HEADER_NAME);
        // Constant-time comparison, so the key can't be guessed by timing responses.
        if (provided != null && MessageDigest.isEqual(expectedKey, provided.getBytes(StandardCharsets.UTF_8))) {
            chain.doFilter(request, response);
            return;
        }
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType("application/json");
        response.getWriter().write("{\"error\":\"Missing or invalid API key\"}");
    }
}