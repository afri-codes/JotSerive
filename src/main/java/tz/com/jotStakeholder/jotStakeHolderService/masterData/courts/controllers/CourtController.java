package tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.controllers;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.ApiResponseUtil;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.CustomApiResponse;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.service.CourtService;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/master-data")

public class CourtController {
    private static final Logger log = LoggerFactory.getLogger(CourtController.class);
    private final CourtService courtService;
    private final ApiResponseUtil apiResponseUtil;

    @Operation(summary = "Save or add new court list")
    @GetMapping("/sync-courts")
    public ResponseEntity<?> saveCourt() {
        courtService.addCourt();
        return apiResponseUtil.getResponse("Courts data saved successfully", ResponseEnum.SUCCESS);
    }

    @Operation(summary = "Get all courts list")
    @GetMapping("/courts")
    public ResponseEntity<?> getAll() {
        List<MasterDataResponseDto> data = courtService.getAll();
        return apiResponseUtil.getResponse("courts retrieved successfully", data,ResponseEnum.SUCCESS);

    }

    @Operation(summary = "Get all court list")
    @PostMapping("/court/list")
    public String getCourtList(@RequestBody String esbBody) throws Exception {
        String data =
                courtService.getCourtList(esbBody);
        log.info("Courts response two: {}", data);
        return data;
    }
}
