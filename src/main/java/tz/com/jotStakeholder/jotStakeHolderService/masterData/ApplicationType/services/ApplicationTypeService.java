package tz.com.jotStakeholder.jotStakeHolderService.masterData.ApplicationType.services;

import tz.com.jotStakeholder.jotStakeHolderService.masterData.ApplicationType.dto.ApplicationTypeDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ApplicationType.entities.ApplicationType;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;

import java.util.List;
import java.util.Optional;

public interface ApplicationTypeService {
    ApplicationType add(ApplicationTypeDto applicationTypeDto);
    List<MasterDataResponseDto> getAll();
    Optional<ApplicationType> getApplicationTypeById(Long applicationId);
    ApplicationType deleteById(Long applicationId);
    ApplicationType updateApplicationType(Long applicationId, ApplicationTypeDto applicationTypeDto);
    void fetchAndSaveApplicationType();
    String getApplicationTypeList(String esbBody) throws Exception;
}
