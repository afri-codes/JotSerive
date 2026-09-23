package tz.com.jotStakeholder.jotStakeHolderService.masterData.Institutions.controllers;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.ApiResponseUtil;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.services.CaseSubTypeService;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Institutions.services.InstitutionService;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;

import java.util.List;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/master-data")
public class InstitutionController {
    private final InstitutionService institutionService;
    private final ApiResponseUtil apiResponseUtil;

    @Operation(summary = "Sync institution from external API")
    @GetMapping("/sync-institution")
    public ResponseEntity<?> syncCaseSubType() {
        institutionService.fetchAndSaveInstitution();
        return apiResponseUtil.getResponse("Institution synced successfully", ResponseEnum.SUCCESS);
    }

    @GetMapping("/institution")
    public ResponseEntity<?> getAll() {
        List<MasterDataResponseDto> data = institutionService.getAll();
        return apiResponseUtil.getResponse("Institution synced successfully", data,ResponseEnum.SUCCESS);

    }

    @Operation(summary = "Get all institution list")
    @PostMapping("/institution/list")
    public String getInstitutionList(@RequestBody String esbBody) throws Exception {
        String data =
                institutionService.getInstitutionList(esbBody);
        log.info("Institution response two: {}", data);
        return data;
    }
}
