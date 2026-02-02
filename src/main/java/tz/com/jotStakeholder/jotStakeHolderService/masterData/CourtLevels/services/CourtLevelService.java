package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.services;


import org.springframework.data.domain.Page;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.dto.CourtLevelDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.entities.CourtLevels;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;

import org.springframework.data.domain.Pageable;
import java.util.List;
import java.util.Optional;

public interface CourtLevelService {
    CourtLevels add(CourtLevelDto courtLevel);
    Page<MasterDataResponseDto> getAll(Pageable pageable);
    Optional<CourtLevels> getCourtlevelById(Long courtLevelId);
    CourtLevels deleteById(Long courtLevelId);
    CourtLevels updateCourtLevel(Long courtLevelId, CourtLevelDto courtLevel);
    void fetchAndSaveCourtLevels();
}
