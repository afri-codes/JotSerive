package tz.com.jotStakeholder.jotStakeHolderService.masterData.Institutions.services;

import tz.com.jotStakeholder.jotStakeHolderService.masterData.Institutions.dto.InstitutionDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Institutions.entities.Institution;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;

import java.util.List;
import java.util.Optional;

public interface InstitutionService {
    Institution add(InstitutionDto  institutionDto);
    List<MasterDataResponseDto> getAll();
    Optional<Institution> getInstitutionById(Long institutionId);
    Institution deleteById(Long institutionId);
    Institution updateInstitution(Long institutionId, InstitutionDto institutionDto);
    void fetchAndSaveInstitution();
    String getInstitutionList(String esbBody) throws Exception;
}
