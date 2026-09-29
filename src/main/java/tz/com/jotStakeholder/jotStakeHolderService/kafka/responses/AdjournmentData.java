package tz.com.jotStakeholder.jotStakeHolderService.kafka.responses;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Getter;
import lombok.Setter;
import java.time.LocalDate;

@Getter
@Setter
public class AdjournmentData {

    @JsonProperty("stageDate")
    private LocalDate stageDate;

    @JsonProperty("nextStage")
    private String nextStage;

    @JsonProperty("order")
    private String order;

    @JsonProperty("caseReference")
    private String caseReference;

    @JsonProperty("appealReference")
    private String appealReference;

    @JsonProperty("noticeReference")
    private String noticeReference;
}

