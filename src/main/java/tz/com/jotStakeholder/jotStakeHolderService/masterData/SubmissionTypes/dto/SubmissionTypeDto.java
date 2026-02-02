package tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.dto;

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
public class SubmissionTypeDto {

    private Long id;
    @JsonProperty("name")
    private String name;
    @JsonProperty("description")
    private String description;
    @JsonProperty("case_register_id")
    private Long caseRegisterId;
    private UUID createdBy;

}
