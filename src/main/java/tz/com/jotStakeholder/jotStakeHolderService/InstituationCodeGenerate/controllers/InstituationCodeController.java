package tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.controllers;

import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.dto.InstituationCodeDto;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.service.CodeGenerateService;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.ApiResponseUtil;

import java.util.UUID;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/institution")
public class InstituationCodeController {
    private final CodeGenerateService codeGenerateService;
    private final ApiResponseUtil apiResponseUtil;

    @PostMapping("/generate")
    public ResponseEntity<?> generateApiKey(
            @RequestBody InstituationCodeDto dto) {
         codeGenerateService.generateInstituationCode(dto);
        return apiResponseUtil.getResponse(null, null, "Institution generated code successfully, please wait for approval", ResponseEnum.SUCCESS);
    }

    @Operation(summary = "Institution registration via esb")
    @PostMapping("/registration")
    public String generateViaEsbApiKey(@Valid @RequestBody String dto) throws Exception {
        return codeGenerateService.generateInstitutionViaEsbCode(dto);
    }

    @PostMapping("/approval/{uuid}")
    public ResponseEntity<?> code_approved(@PathVariable UUID uuid){
        var approved_code = codeGenerateService.approvedCode(uuid);
        return apiResponseUtil.getResponse(null, approved_code,"Code approved successfully", ResponseEnum.SUCCESS);
    }
}
