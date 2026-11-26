package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.AppealCaseDto;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CaseBillOfCostDto;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CivilApplicationDto;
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
    @PostMapping("/plaint")
    public CustomApiResponse civilPlaint(@Valid @RequestBody CivilPlaintDto civilPlaintDto) {
        Admission admission = civilEFilingService.plaintCase(civilPlaintDto);
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("caseCode", admission.getUuid());
        return CustomApiResponse.ok("Case filed successfully. Please upload documents.", responseData);
    }

    @Operation(summary = "File civil Application")
    @PostMapping("/application")
    public CustomApiResponse civilApplication(@Valid @RequestBody CivilApplicationDto applicationDto) {
        var applicationCase = civilEFilingService.applicationCase(applicationDto);
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("CaseCode", applicationCase.getUuid());
        return CustomApiResponse.ok("Application Case filed successfully Please Upload Documents", responseData);
    }

    @Operation(summary = "File civil Appeal against final decision")
    @PostMapping("/appeal-final-decision")
    public CustomApiResponse appealCase(@Valid @RequestBody AppealCaseDto appealCaseDto) {
        var appealCase = civilEFilingService.appealCase(appealCaseDto);
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("CaseCode", appealCase.getUuid());
        return CustomApiResponse.ok("Appeal Case filed successfully Please Upload Documents", responseData);
    }


    @Operation(summary = "File civil Bill of Cost")
    @PostMapping("/bill-of-cost")
    public CustomApiResponse billOfCost(@Valid @RequestBody CaseBillOfCostDto caseBillOfCostDto) {
        var billCost = civilEFilingService.billOfCost(caseBillOfCostDto);
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("CaseCode", billCost.getUuid());
        return CustomApiResponse.ok("Bill of Cost Case filed successfully Please Upload Documents", responseData);
    }

    @Operation(summary = "File civil Execution of Decree")
    @PostMapping("/civil-execution-of-decree")
    public CustomApiResponse civilExecution(@Valid @RequestBody CaseBillOfCostDto caseBillOfCostDto) {
        var billCost = civilEFilingService.billOfCost(caseBillOfCostDto);
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("CaseCode", billCost.getUuid());
        return CustomApiResponse.ok("Execution Case filed successfully Please Upload Documents", responseData);
    }



}
