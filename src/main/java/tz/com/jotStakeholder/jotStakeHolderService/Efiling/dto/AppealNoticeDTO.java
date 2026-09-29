package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.databind.PropertyNamingStrategies;
import com.fasterxml.jackson.databind.annotation.JsonNaming;
import lombok.*;
import java.time.LocalDate;
import java.util.UUID;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder


@JsonIgnoreProperties(ignoreUnknown = true)
@JsonNaming(PropertyNamingStrategies.SnakeCaseStrategy.class)
public class AppealNoticeDTO {

    private Long id;
    private String noticeReference;
    private LocalDate submissionDate;
    private String particularsNotice;
    private String feeExemption;
    private Boolean published;
    private Boolean submittedToCoa;
    private Long caseReference;
    private Long courtSubmissionId;
    private Long courtId;
    private Long districtId;
    private Long profileId;
    private String noticeCode;
    private String noticeNo;
    private String noticeYear;
    private Boolean isAdmitted;
    private String urgency;
    private String urgentReason;
    private Integer caseRegisterId;
    private Boolean submittMemorandum;
    private Boolean approve;
    private Boolean memorandumToCoa;
    private Boolean admittedMemorandum;
    private Boolean isApplication;
    private Long appealReference;
    private String appealName;
    private Long caseSubtypeId;
    private Long appealCaseReference;
    private Long complainantId;
    private Long respondentId;
    private Boolean isStay;
    private UUID applicationTypeId;
}