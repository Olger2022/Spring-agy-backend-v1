package com.andres.course.agy.springboot.springapi.app.security;

import org.junit.jupiter.api.Test;
import org.springframework.http.ResponseCookie;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JwtCookieUtilTest {

    @Test
    void testLocalCookieUsesLaxAndNonSecureByDefault() {
        JwtCookieUtil util = new JwtCookieUtil();
        ReflectionTestUtils.setField(util, "cookieName", "token");
        ReflectionTestUtils.setField(util, "cookieSecure", false);
        ReflectionTestUtils.setField(util, "cookieSameSite", "Lax");
        ReflectionTestUtils.setField(util, "expiration", 86400000L);

        ResponseCookie cookie = util.createJwtCookie("jwt-value");

        assertEquals("token", cookie.getName());
        assertEquals("Lax", cookie.getSameSite());
        assertTrue(cookie.isHttpOnly());
        assertFalse(cookie.isSecure());
    }

    @Test
    void testVercelCrossSiteCookieEnforcesSecureWhenSameSiteNone() {
        JwtCookieUtil util = new JwtCookieUtil();
        ReflectionTestUtils.setField(util, "cookieName", "token");
        ReflectionTestUtils.setField(util, "cookieSecure", false);
        ReflectionTestUtils.setField(util, "cookieSameSite", "None");
        ReflectionTestUtils.setField(util, "expiration", 86400000L);

        ResponseCookie cookie = util.createJwtCookie("jwt-value");
        ResponseCookie cleanCookie = util.createCleanJwtCookie();

        assertEquals("None", cookie.getSameSite());
        assertTrue(cookie.isHttpOnly());
        assertTrue(cookie.isSecure());
        assertEquals("None", cleanCookie.getSameSite());
        assertTrue(cleanCookie.isSecure());
        assertEquals(0, cleanCookie.getMaxAge().getSeconds());
    }
}
