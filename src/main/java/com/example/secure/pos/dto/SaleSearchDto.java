package com.example.secure.pos.dto;

import com.example.secure.common.dto.SearchDto;
import java.util.List;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class SaleSearchDto extends SearchDto {

    private String id;
    private List<String> idList;
    private String customer;
    private Long customerId;
    private String payment;
    private String searchTerm;
    private Boolean enabled;
}
