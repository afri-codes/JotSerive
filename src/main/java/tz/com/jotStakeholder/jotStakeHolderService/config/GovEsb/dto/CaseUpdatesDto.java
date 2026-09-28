package tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.dto;

import java.time.LocalDateTime;
import java.util.List;

public record CaseUpdatesDto(
        String caseReference,
        String referenceNumber,
        String nextStage,
        List<AssignmentDto> judges,
        LocalDateTime stageDate,
        String order
) {
}
