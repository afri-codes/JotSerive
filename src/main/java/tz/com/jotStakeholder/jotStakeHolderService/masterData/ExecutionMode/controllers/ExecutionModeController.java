package tz.com.jotStakeholder.jotStakeHolderService.masterData.ExecutionMode.controllers;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.ApiResponseUtil;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ExecutionMode.dto.ExecutionModeResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ExecutionMode.services.ExecutionModeService;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;

import java.util.List;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/master-data")

public class ExecutionModeController {
    private final ExecutionModeService executionModeService;
    private final ApiResponseUtil apiResponseUtil;



    @Operation(summary = "Sync execution mode from external API")
    @GetMapping("/sync-execution-mode")
    public ResponseEntity<?> syncExecutionMode() {
        executionModeService.fetchAndSaveExecutionMode();
        return apiResponseUtil.getResponse("execution mode synced successfully", ResponseEnum.SUCCESS);
    }

    @Operation(summary = "Get all execution mode list")
    @GetMapping("/execution-mode")
    public ResponseEntity<?> getAll() {
        List<MasterDataResponseDto> data = executionModeService.getAll();
        return apiResponseUtil.getResponse("execution mode synced successfully", data,ResponseEnum.SUCCESS);

    }

    @Operation(summary = "Get all execution mode list")
    @PostMapping("/execution-mode")
    public String getAllExecutionModeList(@RequestBody String esbBody) throws Exception {
        String data = executionModeService.getAllExecutionMode(esbBody);
        log.info("Execution Mode list response two: {}", data);
        return data;
    }

}

