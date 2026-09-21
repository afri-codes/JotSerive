package tz.com.jotStakeholder.jotStakeHolderService.Efiling.GovesPayload;

import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.dto.CaseSubtypeDto;

import java.util.List;

public record CaseSubtypeData(
        int total,
        List<CaseSubtypeDto> caseSubTypes
) { }
