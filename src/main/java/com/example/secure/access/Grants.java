package com.example.secure.access;

import java.util.Locale;
import org.springframework.security.core.Authentication;

/** The only place that knows how permission / role authority strings are built and checked. */
public final class Grants {
    private Grants() {}

    /** ("Order", "update") -> "order:update" */
    public static String name(String type, String action) {
        return type.toLowerCase(Locale.ROOT) + ":" + action;
    }

    /** "ADMIN" -> "ROLE_ADMIN" (Spring hasRole convention). */
    public static String roleAuthority(String role) {
        String name = role == null ? "" : role.trim();
        if (name.isEmpty()) return "ROLE_";
        return name.startsWith("ROLE_") ? name : "ROLE_" + name;
    }

    public static boolean has(Authentication auth, String permission) {
        return auth != null && auth.isAuthenticated()
            && auth.getAuthorities().stream().anyMatch(g -> permission.equals(g.getAuthority()));
    }

    /** Same semantics as SpEL {@code hasRole('ADMIN')} — accepts "ADMIN" or "ROLE_ADMIN". */
    public static boolean hasRole(Authentication auth, String role) {
        return has(auth, roleAuthority(role));
    }

    /** Same semantics as SpEL {@code hasAnyRole('ADMIN','BRANCH_MANAGER')}. */
    public static boolean hasAnyRole(Authentication auth, String... roles) {
        if (roles == null || roles.length == 0) return false;
        for (String role : roles) {
            if (hasRole(auth, role)) return true;
        }
        return false;
    }
}
