package com.example.secure.pharmacysetting.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PharmacySettingDto {

    private Long id;
    private String name;
    private String phone;
    private String address;
    private String currency;
    private Boolean lowStockAlerts;
    private Boolean expiryAlerts;
    private Boolean rxVerificationRequired;
}
