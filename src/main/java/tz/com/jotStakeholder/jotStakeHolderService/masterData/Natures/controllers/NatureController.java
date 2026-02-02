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
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.services.NatureService;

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
    @GetMapping("/natures")
    public CustomApiResponse getAll(Pageable pageable){
            var natures = natureService.getAll(pageable);
        return CustomApiResponse.ok(
                "Nature retrieved successfully",
                natures.getContent(),
                natures.getNumber(),
                natures.getSize(),
                natures.getTotalElements()
        );
    }

}

