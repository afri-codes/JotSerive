package tz.com.jotStakeholder.jotStakeHolderService.masterData.Stakeholders.contollers;

import io.swagger.v3.oas.annotations.Operation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.ApiResponseUtil;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Stakeholders.services.StakeholderService;

import java.util.List;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/master-data")
public class StakeholderController {
    private final StakeholderService stakeholderService;
    private final ApiResponseUtil apiResponseUtil;

    @Operation(summary = "Sync stakeholders from external API")
    @GetMapping("/sync-stakeholders")
    public ResponseEntity<?> syncCaseSubType() {
        stakeholderService.fetchAndSaveStakeholder();
        return apiResponseUtil.getResponse("Stakeholders synced successfully", ResponseEnum.SUCCESS);
    }

    @GetMapping("/stakeholders")
    public ResponseEntity<?> getAll() {
        List<MasterDataResponseDto> data = stakeholderService.getAll();
        return apiResponseUtil.getResponse("Stakeholders synced successfully", data,ResponseEnum.SUCCESS);

    }

    @Operation(summary = "Get all stakeholders list")
    @PostMapping("/stakeholders/list")
    public String getStakeholderList(@RequestBody String esbBody) throws Exception {
        String data =
                stakeholderService.getStakeholderList(esbBody);
        log.info("Stakeholders response two: {}", data);
        return data;
    }
}
