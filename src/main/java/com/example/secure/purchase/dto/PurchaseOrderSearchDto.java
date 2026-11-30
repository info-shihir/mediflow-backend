package com.example.secure.purchase.dto;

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
public class PurchaseOrderSearchDto extends SearchDto {

    private String id;
    private List<String> idList;
    private String supplier;
    private String branch;
    private String status;
    private String searchTerm;
    private Boolean enabled;
}