package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.services;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.dto.CourtExemptionDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.entities.CourtExemption;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;

import java.util.List;
import java.util.Optional;

public interface CourtExemptionService {
    CourtExemption add(CourtExemptionDto courtExemptionDto);
    List<MasterDataResponseDto> getAll();
    Optional<CourtExemption> getCourtlevelById(Long courtLevelId);
    CourtExemption deleteById(Long courtLevelId);
    CourtExemption updateCourtLevel(Long courtLevelId, CourtExemptionDto courtLevel);
    void fetchAndSaveCourtExemptions();
    String getCourtExemptionList(String esbBody) throws Exception;
}
