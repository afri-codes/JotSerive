package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.controllers;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.ApiResponseUtil;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.CustomApiResponse;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.services.CourtSubmissionService;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;

import java.util.List;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/master-data")

public class CourtSubmissionController {
    private final CourtSubmissionService courtSubmissionService;
    private final ApiResponseUtil apiResponseUtil;



    @Operation(summary = "Sync court submission from external API")
    @GetMapping("/sync-court-submission")
    public ResponseEntity<?> syncCourtSubmission() {
        courtSubmissionService.fetchAndSaveCourtSubmissions();
        return apiResponseUtil.getResponse("court submission synced successfully", ResponseEnum.SUCCESS);
    }

    @Operation(summary = "Get all submission types")
    @GetMapping("/court-submission")
    public ResponseEntity<?> getAll() {
        List<MasterDataResponseDto> data = courtSubmissionService.getAll();
        return apiResponseUtil.getResponse("court submission synced successfully", data,ResponseEnum.SUCCESS);

    }

    @Operation(summary = "Get all court submission list")
    @PostMapping("/court-submission/list")
    public String getAllCourtSubmissionList(@RequestBody String esbBody) throws Exception {
        String data =
                courtSubmissionService.getAllCourtSubmission(esbBody);
        log.info("Court Submission list response two: {}", data);
        return data;
    }

}

