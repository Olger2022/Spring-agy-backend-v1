package com.andres.course.agy.springboot.springapi.app.security;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseCookie;
import org.springframework.stereotype.Component;

import java.time.Duration;

@Component
public class JwtCookieUtil {

    @Value("${jwt.cookie-name:token}")
    private String cookieName;

    @Value("${jwt.cookie-secure:false}")
    private boolean cookieSecure;

    @Value("${jwt.cookie-same-site:Lax}")
    private String cookieSameSite;

    @Value("${jwt.expiration:86400000}")
    private long expiration;

    public ResponseCookie createJwtCookie(String token) {
        String resolvedSameSite = resolveSameSite();
        boolean isCrossSite = "None".equalsIgnoreCase(resolvedSameSite);
        boolean resolvedSecure = resolveSecure(resolvedSameSite);
        return ResponseCookie.from(cookieName, token)
                .httpOnly(true)
                .secure(resolvedSecure)
                .partitioned(isCrossSite)
                .path("/")
                .maxAge(Duration.ofMillis(expiration))
                .sameSite(resolvedSameSite)
                .build();
    }

    public ResponseCookie createCleanJwtCookie() {
        String resolvedSameSite = resolveSameSite();
        boolean isCrossSite = "None".equalsIgnoreCase(resolvedSameSite);
        boolean resolvedSecure = resolveSecure(resolvedSameSite);
        return ResponseCookie.from(cookieName, "")
                .httpOnly(true)
                .secure(resolvedSecure)
                .partitioned(isCrossSite)
                .path("/")
                .maxAge(0)
                .sameSite(resolvedSameSite)
                .build();
    }

    private String resolveSameSite() {
        if (cookieSameSite == null || cookieSameSite.isBlank()) {
            return "Lax";
        }
        return cookieSameSite.trim();
    }

    private boolean resolveSecure(String sameSite) {
        return cookieSecure || "None".equalsIgnoreCase(sameSite);
    }

    public String extractJwtFromRequest(HttpServletRequest request) {
        if (request.getCookies() != null) {
            for (Cookie cookie : request.getCookies()) {
                if (cookieName.equals(cookie.getName()) && cookie.getValue() != null && !cookie.getValue().isBlank()) {
                    return cookie.getValue();
                }
            }
        }

        String authHeader = request.getHeader("Authorization");
        if (authHeader != null && authHeader.startsWith("Bearer ")) {
            return authHeader.substring(7);
        }

        return null;
    }

    public String getCookieName() {
        return cookieName;
    }
}
