package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.dto;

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
public class CourtSubmissionDto {

    private Long id;
    @JsonProperty("name")
    private String name;
    @JsonProperty("case_register_id")
    private Long caseRegisterId;
    private UUID createdBy;

}
