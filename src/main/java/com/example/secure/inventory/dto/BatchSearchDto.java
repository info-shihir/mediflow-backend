package com.example.secure.inventory.dto;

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
public class BatchSearchDto extends SearchDto {

    private Long id;
    private List<Long> idList;
    private String sku;
    private String branch;
    private String medicine;
    private String category;
    private String searchTerm;
    private Boolean lowStockOnly;
    private Integer nearExpiryDays;
    private Boolean enabled;
}