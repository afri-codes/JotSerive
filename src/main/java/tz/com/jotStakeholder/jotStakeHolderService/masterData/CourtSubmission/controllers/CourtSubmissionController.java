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
    public CustomApiResponse getAll(Pageable pageable){
            var courtSubmissions = courtSubmissionService.getAll(pageable);
        return CustomApiResponse.ok(
                "Court Submission retrieved successfully",
                courtSubmissions.getContent(),
                courtSubmissions.getNumber(),
                courtSubmissions.getSize(),
                courtSubmissions.getTotalElements()
        );
    }

}

