package com.example.secure.common.dto;

import java.util.LinkedHashMap;
import java.util.Map;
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
public class SearchDto {

    private int page;
    private int size = 20;
    private Map<String, String> sortKeyOrderMap = new LinkedHashMap<>();
}
