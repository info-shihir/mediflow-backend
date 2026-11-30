package com.example.secure.prescription.dto;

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
public class PrescriptionDto {

    private String patient;
    private String doctor;
    private String date;
    private Integer items;
    private String notes;
    private String medicines;
    private String user;
    private String role;
}