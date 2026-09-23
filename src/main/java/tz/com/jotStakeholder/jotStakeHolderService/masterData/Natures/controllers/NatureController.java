package tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.controllers;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.ApiResponseUtil;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.CustomApiResponse;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.services.NatureService;

import java.util.List;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/master-data")

public class NatureController {
    private final NatureService natureService;
    private final ApiResponseUtil apiResponseUtil;


    @Operation(summary = "Sync natures from external API")
    @GetMapping("/sync-natures")
    public ResponseEntity<?> syncNatures() {
        natureService.fetchAndSaveNature();
        return apiResponseUtil.getResponse("nature synced successfully", ResponseEnum.SUCCESS);
    }

    @Operation(summary = "Get all nature")
    @GetMapping("/case-natures")
    public ResponseEntity<?> getAll() {
        List<MasterDataResponseDto> data = natureService.getAll();
        return apiResponseUtil.getResponse("case nature retrieved successfully", data,ResponseEnum.SUCCESS);

    }

    @Operation(summary = "Get all case nature")
    @PostMapping("/case-natures/list")
    public String getCaseNatureList(@RequestBody String esbBody) throws Exception {
        String data =
                natureService.getAllCaseNature(esbBody);
        log.info("Case nature response two: {}", data);
        return data;
    }

}

