package tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.services;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.dto.CaseSubtypeDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.entities.CaseSubType;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;

import java.util.List;
import java.util.Optional;

public interface CaseSubTypeService {
    CaseSubType add(CaseSubtypeDto courtSubmissionDto);
    List<MasterDataResponseDto> getAll();
    Optional<CaseSubType> getCourtlevelById(Long courtLevelId);
    CaseSubType deleteById(Long courtLevelId);
    CaseSubType updateCourtLevel(Long courtLevelId, CaseSubtypeDto courtLevel);
    void fetchAndSaveCaseSubType();
    String getCaseSubTypeList(String esbBody) throws Exception;
}
