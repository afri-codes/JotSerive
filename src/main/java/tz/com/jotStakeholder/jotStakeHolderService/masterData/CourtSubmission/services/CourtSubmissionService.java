package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.services;


import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.dto.CourtSubmissionDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.entities.CourtSubmission;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;

import java.util.List;
import java.util.Optional;

public interface CourtSubmissionService {
    CourtSubmission add(CourtSubmissionDto courtSubmissionDto);
    List<MasterDataResponseDto> getAll();
    Optional<CourtSubmission> getCourtlevelById(Long courtLevelId);
    CourtSubmission deleteById(Long courtLevelId);
    CourtSubmission updateCourtLevel(Long courtLevelId, CourtSubmissionDto courtLevel);
    void fetchAndSaveCourtSubmissions();
    String getAllCourtSubmission(String esbBody) throws Exception;
}
