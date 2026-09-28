package tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.dto;

import java.time.LocalDate;

public record CaseDecisionDto(
       String caseReference,
       String decisionType,
       String referenceNumber,
       LocalDate decisionDate,
       String decision,
       String proceedings
) {
}
