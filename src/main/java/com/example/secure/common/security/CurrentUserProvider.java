package com.example.secure.common.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class CurrentUserProvider {

    private static final String DEFAULT_COMPANY = "MediFlow";
    private static final String DEFAULT_BRANCH = "Dhanmondi";
    private static final String DEFAULT_BUILDING = "HQ";

    public CurrentUser getCurrentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        String username = auth != null && auth.isAuthenticated() && auth.getName() != null
            ? auth.getName()
            : "system";
        return CurrentUser.builder()
            .username(username)
            .companyId(DEFAULT_COMPANY)
            .branchId(DEFAULT_BRANCH)
            .buildingId(DEFAULT_BUILDING)
            .build();
    }
}
