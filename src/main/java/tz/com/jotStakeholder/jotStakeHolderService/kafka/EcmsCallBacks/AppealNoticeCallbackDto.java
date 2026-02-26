package tz.com.jotStakeholder.jotStakeHolderService.kafka.EcmsCallBacks;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.Getter;
import lombok.Setter;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.AppealNoticeDTO;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.ComplainantDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.RespondentDto;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.responses.AdjournmentData;

import java.util.List;

@Getter
@Setter
@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class AppealNoticeCallbackDto {

    @JsonProperty("appealNoticeData")
    private AppealNoticeDTO appealNoticeData;

//    @JsonProperty("complainantData")
//    private PartyDto complainant;
//
//    @JsonProperty("respondentData")
//    private PartyDto respondent;

    @JsonProperty("complainantData")
    private List<PartyDto> complainantData;

    @JsonProperty("respondentData")
    private List<PartyDto> respondentData;


}

