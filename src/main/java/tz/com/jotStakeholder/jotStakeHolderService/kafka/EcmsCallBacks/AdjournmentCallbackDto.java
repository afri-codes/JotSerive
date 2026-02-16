package tz.com.jotStakeholder.jotStakeHolderService.kafka.EcmsCallBacks;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.responses.AdjournmentData;

@Getter
@Setter
public class AdjournmentCallbackDto {

    @JsonProperty("referenceNumber")
    private String referenceNumber;

    @JsonProperty("adjournmentData")
    private AdjournmentData adjournmentData;

}
