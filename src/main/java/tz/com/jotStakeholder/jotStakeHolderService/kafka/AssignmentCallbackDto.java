package tz.com.jotStakeholder.jotStakeHolderService.kafka;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;

@Getter
@Setter
public class AssignmentCallbackDto {

    @JsonProperty("referenceNumber")
    private String referenceNumber;

    @JsonProperty("profileName")
    private String assignedName;

    @JsonProperty("assignmentData")
    private AssignmentData assignmentData;

}
