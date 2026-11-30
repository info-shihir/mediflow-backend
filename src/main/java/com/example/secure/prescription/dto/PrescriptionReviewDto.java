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
public class PrescriptionReviewDto {

    private String id;
    private PrescriptionChecksDto checks;
    private String notes;
    private String outcome;
    private String user;
    private String role;
}