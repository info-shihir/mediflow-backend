package com.example.secure.user;

import com.example.secure.access.RoleRepository;
import java.util.List;
import java.util.Set;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.annotation.Order;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

/**
 * Optional local/demo accounts matching the Angular login presets.
 * Disabled in production by setting {@code app.security.bootstrap.demo-users=false}.
 */
@Component
@Order(2)
@ConditionalOnProperty(name = "app.security.bootstrap.demo-users", havingValue = "true", matchIfMissing = true)
class BootstrapDemoUsers implements ApplicationRunner {

    private static final Logger log = LoggerFactory.getLogger(BootstrapDemoUsers.class);
    private static final String DEMO_PASSWORD = "mediflow2026";

    private record DemoUser(String username, String roleName) {}

    private static final List<DemoUser> DEMOS = List.of(
        new DemoUser("admin@mediflow.io", "ADMIN"),
        new DemoUser("pharmacist@mediflow.io", "PHARMACIST"),
        new DemoUser("cashier@mediflow.io", "CASHIER"),
        new DemoUser("inventory@mediflow.io", "INVENTORY"),
        new DemoUser("branch@mediflow.io", "BRANCH_MANAGER")
    );

    private final UserRepository users;
    private final RoleRepository roles;
    private final PasswordEncoder encoder;

    BootstrapDemoUsers(UserRepository users, RoleRepository roles, PasswordEncoder encoder) {
        this.users = users;
        this.roles = roles;
        this.encoder = encoder;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String hash = encoder.encode(DEMO_PASSWORD);
        int created = 0;
        for (DemoUser demo : DEMOS) {
            if (users.findByUsernameIgnoreCase(demo.username()).isPresent()) {
                continue;
            }
            var role = roles.findByName(demo.roleName()).orElseThrow();
            var account = new UserAccount(demo.username(), hash);
            account.replaceRoles(Set.of(role));
            users.save(account);
            created++;
        }
        if (created > 0) {
            log.info("Created {} MediFlow demo user(s). Password is the shared demo credential; disable with app.security.bootstrap.demo-users=false.", created);
        }
    }
}
