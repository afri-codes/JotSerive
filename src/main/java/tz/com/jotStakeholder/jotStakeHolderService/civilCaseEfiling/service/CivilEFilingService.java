package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.service;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.*;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CivilApplicationDto;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CivilPlaintDto;

public interface CivilEFilingService {

    Admission plaintCase(CivilPlaintDto civilPlaintDto);

    Admission applicationCase(CivilApplicationDto applicationDto);
}
