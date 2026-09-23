package tz.com.jotStakeholder.jotStakeHolderService.masterData.ApplicationType.controllers;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.ApiResponseUtil;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ApplicationType.services.ApplicationTypeService;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;

import java.util.List;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/master-data")
public class ApplicationTypeController {
    private final ApplicationTypeService applicationTypeService;
    private final ApiResponseUtil apiResponseUtil;

    @Operation(summary = "Sync application type from external API")
    @GetMapping("/sync-application-type")
    public ResponseEntity<?> syncApplicationType() {
        applicationTypeService.fetchAndSaveApplicationType();
        return apiResponseUtil.getResponse("Application type synced successfully", ResponseEnum.SUCCESS);
    }

    @GetMapping("/application-type")
    public ResponseEntity<?> getAll() {
        List<MasterDataResponseDto> data = applicationTypeService.getAll();
        return apiResponseUtil.getResponse("Application type synced successfully", data,ResponseEnum.SUCCESS);

    }

    @Operation(summary = "Get all application type list")
    @PostMapping("/application-type/list")
    public String getApplicationTypeList(@RequestBody String esbBody) throws Exception {
        String data =
                applicationTypeService.getApplicationTypeList(esbBody);
        log.info("Application type response two: {}", data);
        return data;
    }
}
