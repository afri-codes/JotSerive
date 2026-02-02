package tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.controllers;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.ApiResponseUtil;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.CustomApiResponse;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.services.SubmissionTypeService;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/master-data")

public class SubmissionTypeController {
    private final SubmissionTypeService submissionTypeService;
    private final ApiResponseUtil apiResponseUtil;



    @Operation(summary = "Sync submission type from external API")
    @GetMapping("/sync-submission-types")
    public ResponseEntity<?> syncSubmissionTypes() {
        submissionTypeService.fetchAndSaveSubmissionTypes();
        return apiResponseUtil.getResponse("submission type synced successfully", ResponseEnum.SUCCESS);
    }

    @Operation(summary = "Get all submission types")
    @GetMapping("/submission-types")
    public CustomApiResponse getAll(Pageable pageable){
            var submissionTypes = submissionTypeService.getAll(pageable);
        return CustomApiResponse.ok(
                "Submission Type retrieved successfully",
                submissionTypes.getContent(),
                submissionTypes.getNumber(),
                submissionTypes.getSize(),
                submissionTypes.getTotalElements()
        );
    }

}

