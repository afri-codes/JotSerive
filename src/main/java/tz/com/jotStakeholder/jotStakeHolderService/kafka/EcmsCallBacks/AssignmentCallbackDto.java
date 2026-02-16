package tz.com.jotStakeholder.jotStakeHolderService.kafka.EcmsCallBacks;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.responses.AssignmentData;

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
