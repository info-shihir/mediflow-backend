package com.example.secure.user;

import com.example.secure.access.Grants;
import com.example.secure.access.Permission;
import com.example.secure.access.Role;
import com.example.secure.access.RoleRepository;
import com.example.secure.audit.AuditService;
import com.example.secure.audit.AuditType;
import com.example.secure.employee.entity.Employee;
import com.example.secure.employee.repository.EmployeeRepository;
import com.example.secure.session.SessionRevoker;
import com.example.secure.shared.Errors;
import com.example.secure.user.UserDtos.UserView;
import java.time.Clock;
import java.util.Collection;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Anti-escalation rules (enforced here, once):
 *  1. you cannot change your own roles / enabled flag;
 *  2. you can only grant or touch roles whose permissions you hold yourself.
 * New logins must be created from an existing employee profile.
 */
@Service
@Transactional
@RequiredArgsConstructor
public class UserAdminService {

    private final UserRepository users;
    private final RoleRepository roles;
    private final EmployeeRepository employees;
    private final PasswordEncoder encoder;
    private final PasswordPolicy passwordPolicy;
    private final SessionRevoker sessions;
    private final AuditService audit;
    private final Clock clock;

    @Transactional(readOnly = true)
    public Page<UserView> list(Pageable pageable) {
        return users.findAll(pageable).map(this::view);
    }

    public UserView create(Long employeeId, String password, Set<String> roleNames, Authentication actor) {
        if (employeeId == null) {
            throw new Errors.Invalid("Employee is required to create a user");
        }
        Employee employee = employees.findById(employeeId)
            .orElseThrow(() -> new Errors.NotFound("Employee not found"));
        if (!"Active".equalsIgnoreCase(employee.getStatus())) {
            throw new Errors.Invalid("Only Active employees can receive a login");
        }
        if (StringUtils.isNotBlank(employee.getLinkedUsername())) {
            throw new Errors.Conflict("This employee already has a linked login");
        }
        if (users.existsByEmployeeId(employeeId)) {
            throw new Errors.Conflict("This employee already has a user account");
        }

        String username = resolveUsername(employee);
        if (users.existsByUsernameIgnoreCase(username)) {
            throw new Errors.Conflict("Username already taken: " + username);
        }
        passwordPolicy.validate(password, username);
        Set<Role> granted = resolveRoles(roleNames, actor);

        var user = new UserAccount(username, encoder.encode(password));
        user.setEmployeeId(employee.getId());
        user.replaceRoles(granted);
        users.save(user);

        employee.setLinkedUsername(username);
        employees.save(employee);

        audit.record(
            AuditType.USER_CREATED,
            actor.getName(),
            user.getUsername() + " linked to " + employee.getEmployeeCode());
        return view(user);
    }

    public UserView setRoles(Long id, Set<String> roleNames, Authentication actor) {
        UserAccount user = load(id);
        rejectSelf(user, actor);
        requireHolds(actor, user.getRoles());
        user.replaceRoles(resolveRoles(roleNames, actor));
        sessions.revokeAll(user.getUsername());
        audit.record(AuditType.USER_ROLES_CHANGED, actor.getName(), user.getUsername() + " -> " + roleNames);
        return view(user);
    }

    public UserView setEnabled(Long id, boolean enabled, Authentication actor) {
        UserAccount user = load(id);
        rejectSelf(user, actor);
        requireHolds(actor, user.getRoles());
        user.setEnabled(enabled);
        if (!enabled) sessions.revokeAll(user.getUsername());
        audit.record(AuditType.USER_ENABLED_CHANGED, actor.getName(), user.getUsername() + " enabled=" + enabled);
        return view(user);
    }

    public UserView resetPassword(Long id, String password, Authentication actor) {
        UserAccount user = load(id);
        rejectSelf(user, actor);
        requireHolds(actor, user.getRoles());
        passwordPolicy.validate(password, user.getUsername());
        user.setPasswordHash(encoder.encode(password));
        sessions.revokeAll(user.getUsername());
        audit.record(AuditType.USER_PASSWORD_RESET, actor.getName(), user.getUsername());
        return view(user);
    }

    public UserView update(
        Long id,
        Long employeeId,
        Set<String> roleNames,
        Boolean enabled,
        String password,
        Authentication actor) {
        UserAccount user = load(id);
        rejectSelf(user, actor);
        requireHolds(actor, user.getRoles());

        boolean revokeSessions = false;

        if (employeeId != null) {
            linkEmployee(user, employeeId, actor);
            revokeSessions = true;
        } else if (user.getEmployeeId() == null) {
            throw new Errors.Invalid("Employee is required for this user");
        }

        if (roleNames != null && !roleNames.isEmpty()) {
            user.replaceRoles(resolveRoles(roleNames, actor));
            audit.record(AuditType.USER_ROLES_CHANGED, actor.getName(), user.getUsername() + " -> " + roleNames);
            revokeSessions = true;
        }

        if (enabled != null && enabled != user.isEnabled()) {
            user.setEnabled(enabled);
            audit.record(AuditType.USER_ENABLED_CHANGED, actor.getName(), user.getUsername() + " enabled=" + enabled);
            if (!enabled) revokeSessions = true;
        }

        if (password != null && !password.isBlank()) {
            passwordPolicy.validate(password, user.getUsername());
            user.setPasswordHash(encoder.encode(password));
            audit.record(AuditType.USER_PASSWORD_RESET, actor.getName(), user.getUsername());
            revokeSessions = true;
        }

        if (revokeSessions) sessions.revokeAll(user.getUsername());
        return view(user);
    }

    private void linkEmployee(UserAccount user, Long employeeId, Authentication actor) {
        if (employeeId.equals(user.getEmployeeId())) {
            return;
        }

        Employee employee = employees.findById(employeeId)
            .orElseThrow(() -> new Errors.NotFound("Employee not found"));
        if (!"Active".equalsIgnoreCase(employee.getStatus())) {
            throw new Errors.Invalid("Only Active employees can be linked to a login");
        }

        boolean linkedToSomeoneElse = StringUtils.isNotBlank(employee.getLinkedUsername())
            && !employee.getLinkedUsername().equalsIgnoreCase(user.getUsername());
        if (linkedToSomeoneElse || (users.existsByEmployeeId(employeeId) && !employeeId.equals(user.getEmployeeId()))) {
            throw new Errors.Conflict("This employee already has a linked login");
        }

        if (user.getEmployeeId() != null) {
            employees.findById(user.getEmployeeId()).ifPresent(previous -> {
                previous.setLinkedUsername(null);
                employees.save(previous);
            });
        }

        String username = resolveUsername(employee);
        if (!username.equalsIgnoreCase(user.getUsername()) && users.existsByUsernameIgnoreCase(username)) {
            throw new Errors.Conflict("Username already taken: " + username);
        }

        // UserAccount username is final via constructor field — use reflection-free path:
        // username column is private without setter; add setUsername for reassignment.
        user.setUsername(username);
        user.setEmployeeId(employee.getId());
        employee.setLinkedUsername(username);
        employees.save(employee);
        audit.record(
            AuditType.USER_EMPLOYEE_CHANGED,
            actor.getName(),
            user.getUsername() + " linked to " + employee.getEmployeeCode());
    }

    public void revokeSessions(Long id, Authentication actor) {
        UserAccount user = load(id);
        sessions.revokeAll(user.getUsername());
        audit.record(AuditType.SESSIONS_REVOKED, actor.getName(), user.getUsername());
    }

    private UserAccount load(Long id) {
        return users.findById(id).orElseThrow(() -> new Errors.NotFound("User not found"));
    }

    private Set<Role> resolveRoles(Set<String> names, Authentication actor) {
        Set<Role> found = Set.copyOf(roles.findByNameIn(names));
        if (found.size() != names.size()) throw new Errors.Invalid("Unknown role in request");
        requireHolds(actor, found);
        return found;
    }

    private static void requireHolds(Authentication actor, Collection<Role> targetRoles) {
        boolean ok = targetRoles.stream()
            .flatMap(r -> r.getPermissions().stream())
            .map(Permission::getName)
            .allMatch(p -> Grants.has(actor, p));
        if (!ok) throw new AccessDeniedException("Cannot grant or modify permissions you do not hold");
    }

    private static void rejectSelf(UserAccount target, Authentication actor) {
        if (target.getUsername().equalsIgnoreCase(actor.getName())) {
            throw new Errors.Conflict("You cannot change your own roles or status");
        }
    }

    private static String resolveUsername(Employee employee) {
        if (StringUtils.isNotBlank(employee.getEmail())) {
            String email = employee.getEmail().trim().toLowerCase(Locale.ROOT);
            if (email.matches("[A-Za-z0-9._@+-]+") && email.length() >= 3) {
                return email;
            }
        }
        String code = employee.getEmployeeCode().trim().toLowerCase(Locale.ROOT).replace(' ', '_');
        if (!code.matches("[A-Za-z0-9._@+-]+")) {
            throw new Errors.Invalid("Cannot derive a valid username from this employee");
        }
        return code;
    }

    private UserView view(UserAccount u) {
        Set<String> roleNames = u.getRoles().stream().map(Role::getName).collect(Collectors.toCollection(TreeSet::new));
        String employeeCode = null;
        String employeeName = null;
        if (u.getEmployeeId() != null) {
            Employee emp = employees.findById(u.getEmployeeId()).orElse(null);
            if (emp != null) {
                employeeCode = emp.getEmployeeCode();
                employeeName = emp.getFullName();
            }
        }
        return new UserView(
            u.getId(),
            u.getUsername(),
            u.isEnabled(),
            u.isLocked(clock.instant()),
            roleNames,
            u.getEmployeeId(),
            employeeCode,
            employeeName);
    }
}
