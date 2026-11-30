package com.example.secure.order.dto;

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
public class OrderSearchDto extends SearchDto {

    private Long id;
    private String owner;
    private String title;
    private String searchTerm;
    private Boolean enabled;
}