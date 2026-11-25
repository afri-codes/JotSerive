package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CivilPlaintDto;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.service.CivilAdmissionService;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.service.CivilEFilingService;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.ApiResponseUtil;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.CustomApiResponse;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/civil-case")
public class CivilFileController {

    private final CivilEFilingService civilEFilingService;
    private final ApiResponseUtil apiResponseUtil;

    @Operation(summary = "File civil Plaint")
    @PostMapping("/civil-plaint")
    public CustomApiResponse civilPlaint(@Valid @RequestBody CivilPlaintDto civilPlaintDto) {
        var civilPlaint = civilEFilingService.plaintCase(civilPlaintDto);
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("CaseCode", civilPlaint.getUuid());
        return CustomApiResponse.ok(" Case filed successfully Please Upload Documents", responseData);
    }

}