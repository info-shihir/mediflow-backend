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
public class PrescriptionChecksDto {

    private boolean identity;
    private boolean legibility;
    private boolean allergy;
    private boolean appropriateness;
}