package tz.com.jotStakeholder.jotStakeHolderService.kafka;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class AdjournmentCallbackDto {

    @JsonProperty("referenceNumber")
    private String referenceNumber;

    @JsonProperty("adjournmentData")
    private AdjournmentData adjournmentData;

}
