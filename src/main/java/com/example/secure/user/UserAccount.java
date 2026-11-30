package com.example.secure.user;

import com.example.secure.access.Role;
import com.example.secure.config.SecurityProps;
import jakarta.persistence.*;
import java.time.Duration;
import java.time.Instant;
import java.util.HashSet;
import java.util.Locale;
import java.util.Set;
import org.hibernate.annotations.CreationTimestamp;

/** Rich entity: lockout rules live here, not in a service. */
@Entity
@Table(name = "users")
public class UserAccount {

    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String username;                      // always stored lower-case

    @Column(name = "password_hash", nullable = false)
    private String passwordHash;

    private boolean enabled = true;
    private int failedAttempts;
    private Instant lockedUntil;

    @Column(name = "employee_id")
    private Long employeeId;

    @Column(length = 4)
    private String pin;

    @Column(name = "two_factor_enabled", nullable = false)
    private boolean twoFactorEnabled = false;

    @Column(name = "avatar_bg", length = 20)
    private String avatarBg;

    @Column(length = 120)
    private String shift;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(name = "user_roles",
        joinColumns = @JoinColumn(name = "user_id"),
        inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    @CreationTimestamp
    @Column(updatable = false)
    private Instant createdAt;

    @Version
    private long version;

    protected UserAccount() {}

    public UserAccount(String username, String passwordHash) {
        this.username = username.toLowerCase(Locale.ROOT);
        this.passwordHash = passwordHash;
    }

    public boolean isLocked(Instant now) {
        return lockedUntil != null && lockedUntil.isAfter(now);
    }

    /** Progressive lockout: base * 2^(failures beyond the threshold), capped at maxDuration. */
    public void registerFailure(SecurityProps.Lockout policy, Instant now) {
        failedAttempts++;
        if (failedAttempts >= policy.maxAttempts()) {
            long doublings = Math.min(failedAttempts - policy.maxAttempts(), 20);
            Duration lock = policy.baseDuration().multipliedBy(1L << doublings);
            if (lock.compareTo(policy.maxDuration()) > 0) lock = policy.maxDuration();
            lockedUntil = now.plus(lock);
        }
    }

    public void replaceRoles(Set<Role> newRoles) {
        roles.clear();
        roles.addAll(newRoles);
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
        this.failedAttempts = 0;
        this.lockedUntil = null;
    }

    public Long getId() { return id; }
    public String getUsername() { return username; }
    public void setUsername(String username) {
        this.username = username.toLowerCase(Locale.ROOT);
    }
    public String getPasswordHash() { return passwordHash; }
    public boolean isEnabled() { return enabled; }
    public void setEnabled(boolean enabled) { this.enabled = enabled; }
    public Long getEmployeeId() { return employeeId; }
    public void setEmployeeId(Long employeeId) { this.employeeId = employeeId; }
    public String getPin() { return pin; }
    public void setPin(String pin) { this.pin = pin; }
    public boolean isTwoFactorEnabled() { return twoFactorEnabled; }
    public void setTwoFactorEnabled(boolean twoFactorEnabled) { this.twoFactorEnabled = twoFactorEnabled; }
    public String getAvatarBg() { return avatarBg; }
    public void setAvatarBg(String avatarBg) { this.avatarBg = avatarBg; }
    public String getShift() { return shift; }
    public void setShift(String shift) { this.shift = shift; }
    public Set<Role> getRoles() { return roles; }
}
