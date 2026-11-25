package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CivilPlaintDto;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.service.CivilEFilingService;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.CustomApiResponse;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/civil-case")
public class CivilFileController {

    private final CivilEFilingService civilEFilingService;

    @Operation(summary = "File civil plaint")
    @PostMapping("/civil-plaint")
    public CustomApiResponse civilPlaint(@RequestHeader(value = "X-API-KEY", required = false) String apiKey,
                                         @Valid @RequestBody CivilPlaintDto civilPlaintDto) {
        Admission admission = civilEFilingService.plaintCase(apiKey, civilPlaintDto);
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("caseCode", admission.getUuid());
        responseData.put("referenceNumber", admission.getReferenceNumber());
        return CustomApiResponse.ok("Case filed successfully. Please upload documents.", responseData);
    }

}
