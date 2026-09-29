package tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.dto;

import java.time.LocalDateTime;
import java.util.List;

public record CoaCaseUpdateDto(
                               String noticeReference,
                               String appealReference,
                               String caseStatus,
                               String nextStage,
                               List<AssignmentDto> judges,
                               LocalDateTime stageDate,
                               String order) {
}
