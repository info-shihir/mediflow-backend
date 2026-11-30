package com.example.secure.profile.service;

import com.example.secure.access.Role;
import com.example.secure.audit.AuditService;
import com.example.secure.audit.AuditType;
import com.example.secure.common.exception.UserInformException;
import com.example.secure.employee.entity.Employee;
import com.example.secure.employee.repository.EmployeeRepository;
import com.example.secure.profile.dto.ChangePasswordDto;
import com.example.secure.profile.dto.ProfileResponse;
import com.example.secure.profile.dto.ProfileUpdateDto;
import com.example.secure.shared.Errors;
import com.example.secure.user.PasswordPolicy;
import com.example.secure.user.UserAccount;
import com.example.secure.user.UserRepository;
import java.util.Locale;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.apache.commons.lang3.StringUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ProfileService {

    private final UserRepository users;
    private final EmployeeRepository employees;
    private final PasswordEncoder encoder;
    private final PasswordPolicy passwordPolicy;
    private final AuditService audit;

    @Transactional(readOnly = true)
    public ProfileResponse getProfile(String username) {
        UserAccount user = loadUser(username);
        return toResponse(user);
    }

    @Transactional
    public ProfileResponse updateProfile(String username, ProfileUpdateDto dto) {
        UserAccount user = loadUser(username);

        if (user.getEmployeeId() != null) {
            Employee employee = employees.findById(user.getEmployeeId())
                .orElseThrow(() -> new UserInformException("Linked employee not found"));
            if (StringUtils.isNotBlank(dto.getFullName())) {
                employee.setFullName(dto.getFullName().trim());
            }
            if (dto.getEmail() != null) {
                employee.setEmail(blankToNull(dto.getEmail()));
            }
            if (dto.getPhone() != null) {
                employee.setPhone(blankToNull(dto.getPhone()));
            }
            if (StringUtils.isNotBlank(dto.getDesignation())) {
                employee.setDesignation(dto.getDesignation().trim());
            }
            if (dto.getDepartment() != null) {
                employee.setDepartment(blankToNull(dto.getDepartment()));
            }
            if (StringUtils.isNotBlank(dto.getBranch())) {
                employee.setBranch(dto.getBranch().trim());
            }
            if (dto.getNotes() != null) {
                employee.setNotes(blankToNull(dto.getNotes()));
            }
            employees.save(employee);
        }

        if (dto.getShift() != null) {
            user.setShift(blankToNull(dto.getShift()));
        }
        if (dto.getPin() != null) {
            String pin = dto.getPin().trim();
            if (StringUtils.isNotBlank(pin) && !pin.matches("\\d{4}")) {
                throw new UserInformException("PIN must be exactly 4 digits");
            }
            user.setPin(StringUtils.isBlank(pin) ? null : pin);
        }
        if (dto.getTwoFactorEnabled() != null) {
            user.setTwoFactorEnabled(dto.getTwoFactorEnabled());
        }
        if (dto.getAvatarBg() != null) {
            user.setAvatarBg(blankToNull(dto.getAvatarBg()));
        }
        users.save(user);
        audit.record(AuditType.USER_ENABLED_CHANGED, username, "Profile updated");
        return toResponse(user);
    }

    @Transactional
    public void changePassword(String username, ChangePasswordDto dto) {
        UserAccount user = loadUser(username);
        if (!encoder.matches(dto.getCurrentPassword(), user.getPasswordHash())) {
            throw new UserInformException("Current password is incorrect");
        }
        passwordPolicy.validate(dto.getNewPassword(), username);
        user.setPasswordHash(encoder.encode(dto.getNewPassword()));
        users.save(user);
        audit.record(AuditType.USER_PASSWORD_RESET, username, "Self password change");
    }

    private UserAccount loadUser(String username) {
        return users.findByUsernameIgnoreCase(username)
            .orElseThrow(() -> new Errors.NotFound("User not found"));
    }

    private ProfileResponse toResponse(UserAccount user) {
        Set<String> roles = user.getRoles().stream()
            .map(Role::getName)
            .collect(Collectors.toCollection(TreeSet::new));
        Set<String> permissions = user.getRoles().stream()
            .flatMap(r -> r.getPermissions().stream())
            .map(p -> p.getName())
            .collect(Collectors.toCollection(TreeSet::new));

        ProfileResponse.ProfileResponseBuilder builder = ProfileResponse.builder()
            .username(user.getUsername())
            .roles(roles)
            .permissions(permissions)
            .employeeId(user.getEmployeeId())
            .shift(user.getShift())
            .pin(user.getPin())
            .twoFactorEnabled(user.isTwoFactorEnabled())
            .avatarBg(StringUtils.isNotBlank(user.getAvatarBg()) ? user.getAvatarBg() : "#D6F599");

        if (user.getEmployeeId() != null) {
            employees.findById(user.getEmployeeId()).ifPresent(emp -> {
                builder.employeeCode(emp.getEmployeeCode())
                    .fullName(emp.getFullName())
                    .email(emp.getEmail())
                    .phone(emp.getPhone())
                    .designation(emp.getDesignation())
                    .department(emp.getDepartment())
                    .branch(emp.getBranch())
                    .joinDate(emp.getJoinDate())
                    .status(emp.getStatus())
                    .notes(emp.getNotes());
            });
        } else {
            builder.fullName(displayName(user.getUsername()))
                .email(user.getUsername().contains("@") ? user.getUsername() : null)
                .branch("Downtown Flagship")
                .designation(roles.isEmpty() ? "Staff" : roles.iterator().next());
        }
        return builder.build();
    }

    private static String displayName(String username) {
        String base = username.contains("@") ? username.substring(0, username.indexOf('@')) : username;
        String[] parts = base.replace('.', ' ').replace('_', ' ').split("\\s+");
        StringBuilder sb = new StringBuilder();
        for (String part : parts) {
            if (part.isBlank()) continue;
            if (!sb.isEmpty()) sb.append(' ');
            sb.append(part.substring(0, 1).toUpperCase(Locale.ROOT));
            if (part.length() > 1) sb.append(part.substring(1).toLowerCase(Locale.ROOT));
        }
        return sb.isEmpty() ? username : sb.toString();
    }

    private static String blankToNull(String value) {
        return StringUtils.isNotBlank(value) ? value.trim() : null;
    }
}
