package tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;

public record AdmittingResponseDto(
        String referenceNumber,
        String caseReference,
        String caseCode,
        String caseNo,
        Labels status,
        String reason
) {
}
