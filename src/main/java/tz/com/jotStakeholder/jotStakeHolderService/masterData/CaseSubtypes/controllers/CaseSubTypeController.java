package tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.controllers;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.ApiResponseUtil;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.CustomApiResponse;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.services.CaseSubTypeService;
import org.springframework.data.domain.Pageable;


@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/master-data")

public class CaseSubTypeController {
    private final CaseSubTypeService caseSubTypeService;
    private final ApiResponseUtil apiResponseUtil;

    @Operation(summary = "Sync case subType from external API")
    @GetMapping("/sync-case-subtypes")
    public ResponseEntity<?> syncCaseSubType() {
        caseSubTypeService.fetchAndSaveCaseSubType();
        return apiResponseUtil.getResponse("case subType synced successfully", ResponseEnum.SUCCESS);
    }


    @Operation(summary = "Get all case subType")
    @GetMapping("/case-subtypes")
    public CustomApiResponse getAll(Pageable pageable){
        var caseSubTypes = caseSubTypeService.getAll(pageable);
        return CustomApiResponse.ok(
                "Case SubType retrieved successfully",
                caseSubTypes.getContent(),
                caseSubTypes.getNumber(),
                caseSubTypes.getSize(),
                caseSubTypes.getTotalElements()
        );
    }

}

