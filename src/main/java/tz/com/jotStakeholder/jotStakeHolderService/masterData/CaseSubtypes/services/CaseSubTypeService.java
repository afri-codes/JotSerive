package tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.services;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.dto.CaseSubtypeDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.entities.CaseSubType;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;

import java.util.Optional;

public interface CaseSubTypeService {
    CaseSubType add(CaseSubtypeDto courtSubmissionDto);
    Page<MasterDataResponseDto> getAll(Pageable pageable);
    Optional<CaseSubType> getCourtlevelById(Long courtLevelId);
    CaseSubType deleteById(Long courtLevelId);
    CaseSubType updateCourtLevel(Long courtLevelId, CaseSubtypeDto courtLevel);
    void fetchAndSaveCaseSubType();
}
