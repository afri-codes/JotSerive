package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.service;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.AppealFinalDecisionDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.*;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.AppealCaseDto;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CaseBillOfCostDto;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CivilApplicationDto;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CivilPlaintDto;

public interface CivilEFilingService {

    Admission plaintCase(CivilPlaintDto civilPlaintDto);

    Admission applicationCase(CivilApplicationDto applicationDto);

    Admission appealCase(AppealCaseDto appealCaseDto);

    Admission billOfCost(CaseBillOfCostDto caseBillOfCostDto);
}
