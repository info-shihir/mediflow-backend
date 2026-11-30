package com.example.secure.pharmacysetting.dto.response;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PharmacySettingResponse {

    private Long id;
    private String name;
    private String phone;
    private String address;
    private String currency;
    private Boolean lowStockAlerts;
    private Boolean expiryAlerts;
    private Boolean rxVerificationRequired;
}
