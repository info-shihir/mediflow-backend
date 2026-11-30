package com.example.secure.returns.dto;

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
public class ReturnRecordSearchDto extends SearchDto {

    private String id;
    private List<String> idList;
    private String customer;
    private String status;
    private String searchTerm;
    private Boolean enabled;
}