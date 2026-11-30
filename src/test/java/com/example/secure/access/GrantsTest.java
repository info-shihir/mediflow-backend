package com.example.secure.access;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.TestingAuthenticationToken;
import org.springframework.security.core.Authentication;

class GrantsTest {

    private static Authentication user(String name, String... authorities) {
        return new TestingAuthenticationToken(name, "n/a", authorities);
    }

    @Test
    void has_checksPermissionAuthority() {
        assertThat(Grants.has(user("bob", "order:read"), "order:read")).isTrue();
        assertThat(Grants.has(user("bob", "order:read"), "order:update")).isFalse();
    }

    @Test
    void hasRole_acceptsBareOrPrefixedName() {
        var admin = user("alice", "ROLE_ADMIN", "order:read");
        assertThat(Grants.hasRole(admin, "ADMIN")).isTrue();
        assertThat(Grants.hasRole(admin, "ROLE_ADMIN")).isTrue();
        assertThat(Grants.hasRole(admin, "PHARMACIST")).isFalse();
    }

    @Test
    void hasAnyRole_matchesAnyListedRole() {
        var manager = user("bob", "ROLE_BRANCH_MANAGER", "employee:read");
        assertThat(Grants.hasAnyRole(manager, "ADMIN", "BRANCH_MANAGER")).isTrue();
        assertThat(Grants.hasAnyRole(manager, "ADMIN", "PHARMACIST")).isFalse();
    }

    @Test
    void roleAuthority_normalizesPrefix() {
        assertThat(Grants.roleAuthority("ADMIN")).isEqualTo("ROLE_ADMIN");
        assertThat(Grants.roleAuthority("ROLE_ADMIN")).isEqualTo("ROLE_ADMIN");
    }
}
