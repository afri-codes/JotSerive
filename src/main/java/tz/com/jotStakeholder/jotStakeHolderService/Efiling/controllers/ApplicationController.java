package tz.com.jotStakeholder.jotStakeHolderService.Efiling.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.ApplicationDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.service.CaseEFilingService;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.CustomApiResponse;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/case")
public class ApplicationController {


    private final CaseEFilingService caseEFilingService;

    @Operation(summary = "File civil Application")
    @PostMapping("/attached-application")
    public CustomApiResponse civilApplication(@Valid @RequestBody ApplicationDto applicationDto) {
        var applicationCase = caseEFilingService.applicationCase(applicationDto);
        Map<String, Object> responseData = new HashMap<>();
        return CustomApiResponse.ok("Application Case filed successfully", responseData);
    }


}