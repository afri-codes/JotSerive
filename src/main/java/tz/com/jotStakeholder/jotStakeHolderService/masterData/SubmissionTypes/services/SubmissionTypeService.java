package tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.services;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.dto.SubmissionTypeDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.entities.SubmissionTypes;

import java.util.List;
import java.util.Optional;

public interface SubmissionTypeService {
    SubmissionTypes add(SubmissionTypeDto courtLevel);
    List<MasterDataResponseDto> getAll();
    Optional<SubmissionTypes> getCourtlevelById(Long courtLevelId);
    SubmissionTypes deleteById(Long courtLevelId);
    SubmissionTypes updateCourtLevel(Long courtLevelId, SubmissionTypeDto courtLevel);
    void fetchAndSaveSubmissionTypes();

    String getAllSubmissionTypes(String esbBody) throws Exception;
}
