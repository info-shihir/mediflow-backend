package com.example.secure.common.audit;

import org.apache.commons.lang3.StringUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

/**
 * Resolves ops-audit actor from the authenticated principal.
 * Request-body user/role are ignored for identity (they are not trusted).
 */
@Component
public class AuditActorResolver {

    public String username() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth != null && auth.isAuthenticated() && StringUtils.isNotBlank(auth.getName())
            && !"anonymousUser".equals(auth.getName())) {
            return auth.getName();
        }
        return "system";
    }

    public String role() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || auth.getAuthorities() == null) {
            return "Unknown";
        }
        return auth.getAuthorities().stream()
            .map(GrantedAuthority::getAuthority)
            .filter(a -> a != null && a.startsWith("ROLE_"))
            .map(a -> a.substring("ROLE_".length()))
            .findFirst()
            .orElseGet(() -> auth.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .filter(StringUtils::isNotBlank)
                .findFirst()
                .orElse("Unknown"));
    }
}
