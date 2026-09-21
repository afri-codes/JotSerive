package tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
public class CaseSubtypeDto {

    private Long id;
    @JsonProperty("name")
    private String name;
    @JsonProperty("code")
    private String code;
    @JsonProperty("case_register_id")
    private Long caseRegisterId;
    @JsonProperty("case_subtype_register_id")
    private Long caseSubtypeRegisterId;
    @JsonProperty("case_type_id")
    private Long caseTypeId;
    @JsonProperty("case_category_id")
    private Long caseCategoryId;
//    private UUID createdBy;

}
