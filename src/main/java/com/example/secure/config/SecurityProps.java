package com.example.secure.config;

import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

/** Typed, validated-by-construction settings under app.security.*. */
@ConfigurationProperties("app.security")
public record SecurityProps(
        @DefaultValue("3") int maxSessions,
        @DefaultValue Lockout lockout,
        @DefaultValue Bootstrap bootstrap,
        @DefaultValue Jwt jwt,
        @DefaultValue RateLimit rateLimit) {

    public record Lockout(
            @DefaultValue("5") int maxAttempts,
            @DefaultValue("1m") Duration baseDuration,
            @DefaultValue("1h") Duration maxDuration) {}

    public record Bootstrap(@DefaultValue("admin") String adminUsername, String adminPassword) {}

    /**
     * JWT is issued and validated only by the backend. Claims carry subject only;
     * roles/permissions are always reloaded from the database on each request.
     */
    public record Jwt(
            @DefaultValue("ReplaceThisWithASecureSecretKey1234567890123456") String secret,
            @DefaultValue("1h") Duration expiration) {}

    /** Per-IP request caps enforced in {@code RateLimitFilter}. */
    public record RateLimit(
            @DefaultValue("true") boolean enabled,
            @DefaultValue("10") int loginRequestsPerMinute,
            @DefaultValue("300") int apiRequestsPerMinute) {}
}
