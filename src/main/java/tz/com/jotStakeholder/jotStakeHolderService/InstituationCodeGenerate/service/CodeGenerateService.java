package tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.service;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.dto.InstituationCodeDto;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.entity.InstitutionCode;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.repository.InstituationCodeRepository;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ApiEnvironment;

@Service
@RequiredArgsConstructor
@Slf4j
public class CodeGenerateService {
    private final InstituationCodeRepository instituationCodeRepository;
    private final CodeGenerator codeGenerator;

    @Transactional
    public InstitutionCode generateInstituationCode(InstituationCodeDto dto) {

        if (dto == null || !StringUtils.hasText(dto.getInstitutionName())) {
            throw new IllegalArgumentException(
                    "Institution name is required"
            );
        }

        if (!StringUtils.hasText(dto.getEnvironment())) {
            throw new IllegalArgumentException(
                    "Environment is required"
            );
        }

        String institutionName = dto.getInstitutionName().trim()
                .toUpperCase(java.util.Locale.ROOT);
        ApiEnvironment environment;
        log.info("Environment received :{}", dto.getEnvironment());

        try {
            environment = ApiEnvironment.valueOf(dto.getEnvironment().toUpperCase());
            log.info("3 Environment received :{}", environment);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException(
                    "Invalid environment. Allowed values: DEMO, LIVE"
            );
        }

        var existing = instituationCodeRepository
                .findByInstitutionNameAndEnvironment(
                        institutionName,
                        environment
                );

        if (existing.isPresent()) {
            throw new IllegalStateException(
                    "API key already exists for this institution and environment"
            );
        }

        InstitutionCode apiKey = new InstitutionCode();
        apiKey.setInstitutionName(institutionName);
        apiKey.setEnvironment(environment);
        apiKey.setCreatedBy("SYSTEM");
        apiKey.setApiKey(codeGenerator.generate(environment));
        apiKey.setActive(true);

        return instituationCodeRepository.save(apiKey);
    }
}
