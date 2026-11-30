package com.example.secure.lookup.dto;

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
public class LookupValueSearchDto {

    /** Optional filter: enum name or code (e.g. BRANCHES / branches). */
    private String lookupType;
    private String searchTerm;
    private int page;
    private int size = 200;
}
