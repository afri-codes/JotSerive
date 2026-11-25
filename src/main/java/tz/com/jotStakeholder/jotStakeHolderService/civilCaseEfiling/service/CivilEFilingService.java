package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.service;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.*;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CivilPlaintDto;

public interface CivilEFilingService {

    Admission plaintCase(String apiKey, CivilPlaintDto civilPlaintDto);

}
