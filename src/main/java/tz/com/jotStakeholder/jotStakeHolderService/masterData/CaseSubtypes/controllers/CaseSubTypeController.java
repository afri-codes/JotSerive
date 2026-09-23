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
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;

import java.util.List;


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

    @GetMapping("/case-subtypes")
    public ResponseEntity<?> getAll() {
        List<MasterDataResponseDto> data = caseSubTypeService.getAll();
        return apiResponseUtil.getResponse("case subType synced successfully", data,ResponseEnum.SUCCESS);

    }

    @Operation(summary = "Get all case subTypes list")
    @PostMapping("/case-subtypes/list")
    public String getCaseSubtypeList(@RequestBody String esbBody) throws Exception {
        String data =
                caseSubTypeService.getCaseSubTypeList(esbBody);
        log.info("Case subtype response two: {}", data);
        return data;
    }
}

