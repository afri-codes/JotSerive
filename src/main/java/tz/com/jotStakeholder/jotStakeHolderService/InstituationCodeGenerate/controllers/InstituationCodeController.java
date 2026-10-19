package tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.controllers;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.dto.InstituationCodeDto;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.service.CodeGenerateService;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.ApiResponseUtil;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/code")
public class InstituationCodeController {
    private final CodeGenerateService codeGenerateService;
    private final ApiResponseUtil apiResponseUtil;

    @PostMapping("/generate")
    public ResponseEntity<?> generateApiKey(
            @RequestBody InstituationCodeDto dto) {
        var codeGenerated = codeGenerateService.generateInstituationCode(dto);
        return apiResponseUtil.getResponse(null, codeGenerated, "Institution generated code successfully", ResponseEnum.SUCCESS);
    }
}
