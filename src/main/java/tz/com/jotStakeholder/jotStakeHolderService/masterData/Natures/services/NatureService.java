package tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.services;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.dto.NatureDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.entities.Nature;

import java.util.List;
import java.util.Optional;

public interface NatureService {
    Nature add(NatureDto courtExemptionDto);
    List<MasterDataResponseDto> getAll();
    Optional<Nature> getCourtlevelById(Long courtLevelId);
    Nature deleteById(Long courtLevelId);
    Nature updateCourtLevel(Long courtLevelId, NatureDto courtLevel);
    void fetchAndSaveNature();
    String getAllCaseNature(String esbBody) throws Exception;
}
