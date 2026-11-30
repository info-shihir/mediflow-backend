package com.example.secure.lookup.dto.response;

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
public class LookupValueResponse {

    private Long id;
    private String lookupType;
    private String lookupTypeCode;
    private String lookupTypeLabel;
    private String value;
    private Integer sortOrder;
    private Boolean enabled;
}
