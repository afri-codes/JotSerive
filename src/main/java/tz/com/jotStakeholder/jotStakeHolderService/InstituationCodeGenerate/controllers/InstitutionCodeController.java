package tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.dto.InstitutionCodeDto;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.entity.InstitutionCode;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.service.CodeGenerateService;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.ApiResponseUtil;

import java.util.UUID;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/institution")
public class InstitutionCodeController {
    private final CodeGenerateService codeGenerateService;
    private final ApiResponseUtil apiResponseUtil;

    @PostMapping("/generate")
    public ResponseEntity<?> generateApiKey(
            @RequestBody InstitutionCodeDto dto) {
         codeGenerateService.generateInstitutionCode(dto);
        return apiResponseUtil.getResponse(null, null, "Institution generated code successfully, please wait for approval", ResponseEnum.SUCCESS);
    }

    @Operation(summary = "Institution registration via esb")
    @PostMapping("/registration")
    public String generateViaEsbApiKey(@Valid @RequestBody String dto) throws Exception {
        return codeGenerateService.generateInstitutionViaEsbCode(dto);
    }

    @Operation(summary = "Approval Institution registration to send Api Key via esb")
    @PostMapping("/approval/{uuid}")
    public String code_approved(@PathVariable UUID uuid) throws Exception {
        return codeGenerateService.approvedCode(uuid);
    }

    @Operation(summary = "Approval Institution registration to send Api Key via esb")
    @PostMapping("/approval")
    public String code_approved(@Valid @RequestBody String dto) throws Exception {
        return codeGenerateService.approvedCode_(dto);
    }
}
