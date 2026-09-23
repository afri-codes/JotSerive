package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.controllers;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.ApiResponseUtil;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.CustomApiResponse;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.services.CourtExemptionService;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;

import java.util.List;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/master-data")

public class CourtExemptionController {
    private final CourtExemptionService courtExemptionService;
    private final ApiResponseUtil apiResponseUtil;


    @Operation(summary = "Sync court exemptions from external API")
    @GetMapping("/sync-court-exemptions")
    public ResponseEntity<?> syncCourtExemptions() {
        courtExemptionService.fetchAndSaveCourtExemptions();
        return apiResponseUtil.getResponse("court exemptions synced successfully", ResponseEnum.SUCCESS);
    }


    @Operation(summary = "Get all court exemptions")
    @GetMapping("/court-exemptions")
    public ResponseEntity<?> getAll() {
        List<MasterDataResponseDto> data = courtExemptionService.getAll();
        return apiResponseUtil.getResponse("Court Exemption retrieved successfully", data,ResponseEnum.SUCCESS);

    }

    @Operation(summary = "Get all court exemptions list")
    @PostMapping("/court-exemption/list")
    public String getCourtExemptionList(@RequestBody String esbBody) throws Exception {
        String data =
                courtExemptionService.getCourtExemptionList(esbBody);
        log.info("Court exemption response two: {}", data);
        return data;
    }

}

