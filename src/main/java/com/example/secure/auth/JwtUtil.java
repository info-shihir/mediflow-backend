package com.example.secure.auth;

import com.example.secure.config.SecurityProps;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.security.Keys;
import java.nio.charset.StandardCharsets;
import java.security.Key;
import java.time.Clock;
import java.util.Date;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

/**
 * Issues and validates JWTs. Authority is never trusted from the token —
 * subject is resolved through {@link UserDetailsService} so roles/permissions
 * and lockout state always come from the backend database.
 */
@Component
public class JwtUtil {

    private final Key key;
    private final long expirationMs;
    private final UserDetailsService users;
    private final Clock clock;

    public JwtUtil(SecurityProps props, UserDetailsService users, Clock clock) {
        byte[] secret = props.jwt().secret().getBytes(StandardCharsets.UTF_8);
        if (secret.length < 32) {
            throw new IllegalStateException("app.security.jwt.secret must be at least 32 bytes");
        }
        this.key = Keys.hmacShaKeyFor(secret);
        this.expirationMs = props.jwt().expiration().toMillis();
        this.users = users;
        this.clock = clock;
    }

    public String generateToken(Authentication authentication) {
        Date now = Date.from(clock.instant());
        Date expiry = new Date(now.getTime() + expirationMs);
        return Jwts.builder()
                .setSubject(authentication.getName())
                .setIssuedAt(now)
                .setExpiration(expiry)
                .signWith(key, SignatureAlgorithm.HS256)
                .compact();
    }

    /** Returns a live Authentication with DB-backed authorities, or null if invalid. */
    public Authentication authenticate(String token) {
        String username = parseSubject(token);
        if (username == null || username.isBlank()) {
            return null;
        }
        try {
            UserDetails details = users.loadUserByUsername(username);
            if (!details.isEnabled()
                    || !details.isAccountNonLocked()
                    || !details.isAccountNonExpired()
                    || !details.isCredentialsNonExpired()) {
                return null;
            }
            return new UsernamePasswordAuthenticationToken(details, null, details.getAuthorities());
        } catch (UsernameNotFoundException ex) {
            return null;
        }
    }

    private String parseSubject(String token) {
        try {
            Claims claims = Jwts.parserBuilder()
                    .setSigningKey(key)
                    .build()
                    .parseClaimsJws(token)
                    .getBody();
            return claims.getSubject();
        } catch (JwtException | IllegalArgumentException ex) {
            return null;
        }
    }
}
