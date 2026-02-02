package tz.com.jotStakeholder.jotStakeHolderService.Efiling.service;


import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.ApplicationDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;

public interface CaseEFilingService {

    Admission applicationCase(ApplicationDto applicationDto);
}