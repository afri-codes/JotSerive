package tz.com.jotStakeholder.jotStakeHolderService.kafka.EcmsCallBacks;

import lombok.Data;

import java.time.LocalDate;

@Data
public class CivilDecisionAndProceedingCallBackDto {
     private String caseReference;
     private String noticeReference;
     private String appealReference;
     private String decisionType;
     private String referenceNumber;
     private LocalDate decisionDate;
     private String decision;
     private String proceedings;
}
