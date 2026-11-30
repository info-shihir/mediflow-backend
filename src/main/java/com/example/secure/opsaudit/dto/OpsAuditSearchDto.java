package com.example.secure.opsaudit.dto;

import com.example.secure.common.dto.SearchDto;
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
public class OpsAuditSearchDto extends SearchDto {

    private String username;
    private String event;
    private String entity;
    private String searchTerm;
    private Boolean enabled;
}