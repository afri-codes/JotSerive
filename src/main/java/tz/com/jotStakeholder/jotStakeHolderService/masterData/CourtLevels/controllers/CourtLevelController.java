package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.controllers;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.ApiResponseUtil;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.CustomApiResponse;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.services.CourtLevelService;

import org.springframework.data.domain.Pageable;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/master-data")

public class CourtLevelController {
    private final CourtLevelService courtLevelService;
    private final ApiResponseUtil apiResponseUtil;

    @Operation(summary = "Sync court levels from external API")
    @GetMapping("/sync-court-levels")
    public ResponseEntity<?> syncCourtLevels() {
        courtLevelService.fetchAndSaveCourtLevels();
        return apiResponseUtil.getResponse("Court levels synced successfully", ResponseEnum.SUCCESS);
    }

    @Operation(summary = "Get all court levels")
    @GetMapping("/court-levels")
    public CustomApiResponse getAll(Pageable pageable){
        var courtLevels = courtLevelService.getAll(pageable);
        return CustomApiResponse.ok(
                "Courts Level retrieved successfully",
                courtLevels.getContent(),
                courtLevels.getNumber(),
                courtLevels.getSize(),
                courtLevels.getTotalElements()
        );
    }

}

