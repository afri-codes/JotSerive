package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;


import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;
import lombok.Getter;
import lombok.Setter;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;
@Getter
@Setter
public class AdmissionStatusCallbackDto {



    @JsonProperty("referenceNumber")
    private String referenceNumber;

    @JsonProperty("caseReference")
    private String caseReference;

    @JsonProperty("status")
    private Labels status;

    @JsonProperty("reason")
    private String reason;
}
