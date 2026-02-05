package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;

import lombok.*;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CivilDto {

    private String reference;
    private LocalDate filingDate;
    private String caseNo;
    private String caseYear;
    private String summary;
    private String prayers;
    private String urgency;
    private String urgentReason;
    private String facts;
    private String factsVerification;
    private String currency;
    private String value;
    private Boolean extendedJurisdiction;
    private Long caseSubtypeId;
    private Long courtSubmissionId;
    private Long courtId;
    private Long districtId;
    private Long profileId;
    private Long admissionId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private Boolean hasAppeal;
    private Boolean intentionToAppeal;
    private String caseCode;
    private Boolean isGovernment;
    private Boolean hasExecution;
    private Long complainantId;
    private Long respondentId;
    private String hasReopen;
    private Long cmaCaseReference;
    private String onMediationProcess;
    private String changeRequest;
    private Boolean changeStatus;
    private String mediationStatus;
    private Boolean intentionToInterlocutoryAppeal;
    private Boolean hasInterlocutoryAppeal;
    private Boolean isProbateClose;
    private String probateCloseOrder;
}

