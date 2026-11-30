package com.example.secure.profile.dto;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ProfileUpdateDto {

    private String fullName;
    private String email;
    private String phone;
    private String designation;
    private String department;
    private String branch;
    private String notes;
    private String shift;
    private String pin;
    private Boolean twoFactorEnabled;
    private String avatarBg;
}
