package tz.com.jotStakeholder.jotStakeHolderService.masterData.ExecutionMode.services;


import tz.com.jotStakeholder.jotStakeHolderService.masterData.ExecutionMode.dto.ExecutionModeDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ExecutionMode.entities.ExecutionMode;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;

import java.util.List;
import java.util.Optional;

public interface ExecutionModeService {
    ExecutionMode add(ExecutionModeDto executionModeDto);
    List<MasterDataResponseDto> getAll();
    Optional<ExecutionMode> getExecutionModeById(Long executionModeId);
    ExecutionMode deleteById(Long executionModeId);
    ExecutionMode updateCourtLevel(Long executionModeId, ExecutionModeDto executionModeDto);
    void fetchAndSaveExecutionMode();
    String getAllExecutionMode(String esbBody) throws Exception;
}
