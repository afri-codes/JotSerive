package tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.dto;

import java.time.LocalDate;

public record CoaCaseDecisionDto(
        String noticeReference,
        String appealReference,
        String decisionType,
        String referenceNumber,
        LocalDate decisionDate,
        String decision
) {
}
