package com.example.secure.profile.dto;

import java.time.LocalDate;
import java.util.Set;
import lombok.Builder;
import lombok.Getter;

@Getter
@Builder
public class ProfileResponse {

    private final String username;
    private final Set<String> roles;
    private final Set<String> permissions;
    private final Long employeeId;
    private final String employeeCode;
    private final String fullName;
    private final String email;
    private final String phone;
    private final String designation;
    private final String department;
    private final String branch;
    private final LocalDate joinDate;
    private final String status;
    private final String notes;
    private final String shift;
    private final String pin;
    private final boolean twoFactorEnabled;
    private final String avatarBg;
}
