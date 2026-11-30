package com.example.secure.prescription.dto;

import com.example.secure.common.dto.SearchDto;
import java.util.List;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.experimental.SuperBuilder;

@Getter
@Setter
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
public class PrescriptionSearchDto extends SearchDto {

    private String id;
    private List<String> idList;
    private String patient;
    private String doctor;
    private String status;
    private String searchTerm;
    private Boolean enabled;
    private Boolean needingReviewOnly;
}