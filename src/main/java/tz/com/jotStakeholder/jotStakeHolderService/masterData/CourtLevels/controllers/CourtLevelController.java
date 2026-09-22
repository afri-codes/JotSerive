package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.GovEsbHelper5;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.ApiResponseUtil;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.CustomApiResponse;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.services.CourtLevelService;

import org.springframework.data.domain.Pageable;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataListJsonResponse;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;

import java.util.List;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/master-data")

public class CourtLevelController {
    private final CourtLevelService courtLevelService;
    private final ApiResponseUtil apiResponseUtil;
    private final ObjectMapper objectMapper;
    private final GovEsbHelper5 govEsbHelper5;

    @Operation(summary = "Sync court levels from external API")
    @GetMapping("/sync-court-levels")
    public ResponseEntity<?> syncCourtLevels() {
        courtLevelService.fetchAndSaveCourtLevels();
        return apiResponseUtil.getResponse("Court levels synced successfully", ResponseEnum.SUCCESS);
    }

    @Operation(summary = "Get all court levels")
    @GetMapping("/court-levels")
    public ResponseEntity<?> getAll() {
        List<MasterDataResponseDto> data = courtLevelService.getAll();
        return apiResponseUtil.getResponse("CourtLevel retrieved successfully", data,ResponseEnum.SUCCESS);

    }

    @Operation(summary = "Get all court levels")
    @PostMapping("/court-levels/list")
    public String getCourtLevelList(@RequestBody String esbBody) throws Exception {
        String data = courtLevelService.getCourtLevelList(esbBody);
        String jsonData = objectMapper.writeValueAsString(data);
        log.info("CourtLevel response: {}", jsonData);

        log.info("To govesb: {}", govEsbHelper5.asyncSuccessResponse(
                jsonData,
                "JSON"
        ));

        return govEsbHelper5.asyncSuccessResponse(
                jsonData,
                "JSON"
        );
    }

}

