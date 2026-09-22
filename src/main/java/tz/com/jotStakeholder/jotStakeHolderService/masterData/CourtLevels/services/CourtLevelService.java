package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.services;


import com.fasterxml.jackson.core.JsonProcessingException;
import org.springframework.data.domain.Page;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.dto.CourtLevelDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.entities.CourtLevels;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataListJsonResponse;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface CourtLevelService {
    CourtLevels add(CourtLevelDto courtLevel);
    List<MasterDataResponseDto> getAll();
    MasterDataListJsonResponse getCourtLevelList(String esbBody) throws JsonProcessingException;
    Optional<CourtLevels> getCourtlevelById(Long courtLevelId);
    CourtLevels deleteById(Long courtLevelId);
    CourtLevels updateCourtLevel(Long courtLevelId, CourtLevelDto courtLevel);
    void fetchAndSaveCourtLevels();
}
