package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.apache.kafka.common.protocol.types.Field;

import java.util.List;


@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AppealApplicationNoticeDto {
    @NotNull
    private String appealCaseReference;

    @NotNull
    private String courtSubmissionId;
    private String urgency;
    private String urgentReason;
    @NotNull
    private String applicationTypeId;
    @NotNull
    private String enablingLaw;
    @NotNull
    private String prayers;
    @NotNull
    private String caseSubtypeId;
    @NotNull
    private String nidaNumber;
    @NotNull
    List<ComplainantDto> complainant;
    @NotNull
    List<RespondentDto> respondent;

}