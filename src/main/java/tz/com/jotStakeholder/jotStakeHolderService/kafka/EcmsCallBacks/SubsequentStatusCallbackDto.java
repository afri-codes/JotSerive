package tz.com.jotStakeholder.jotStakeHolderService.kafka.EcmsCallBacks;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;

@Getter
@Setter
public class SubsequentStatusCallbackDto {

    @JsonProperty("referenceNumber")
    private String referenceNumber;

    @JsonProperty("caseReference")
    private String caseReference;

    @JsonProperty("status")
    private Labels status;

    @JsonProperty("reason")
    private String reason;
}
