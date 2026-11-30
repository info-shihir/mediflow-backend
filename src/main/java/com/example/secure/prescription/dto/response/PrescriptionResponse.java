package com.example.secure.prescription.dto.response;

import com.example.secure.prescription.dto.PrescriptionChecksDto;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class PrescriptionResponse {

    private String id;
    private String patient;
    private String doctor;
    private String date;
    private int items;
    private String status;
    private String notes;
    private PrescriptionChecksDto checks;
    private String medicines;
}