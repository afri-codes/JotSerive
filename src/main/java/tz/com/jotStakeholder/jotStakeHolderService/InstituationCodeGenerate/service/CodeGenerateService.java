package tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.ApplicationDto;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.dto.InstituationCodeDto;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.entity.InstitutionCode;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.repository.InstituationCodeRepository;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.GovEsbHelper;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.GovEsbHelper5;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ApiEnvironment;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CodeGenerateService {
    private final InstituationCodeRepository instituationCodeRepository;
    private final CodeGenerator codeGenerator;
    private final GovEsbHelper5 govEsbHelper;

    @Transactional
    public void generateInstituationCode(InstituationCodeDto dto) {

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
        apiKey.setInstitutionAbbreviation(dto.getInstitutionAbbreviation());
        apiKey.setSystemName(dto.getSystemName());
        apiKey.setEnvironment(environment);
        apiKey.setCreatedBy("SYSTEM");
        apiKey.setApiKey(CodeGenerator.generate(environment));
        apiKey.setActive(false);

        instituationCodeRepository.save(apiKey);
    }

    @Transactional
    public String generateInstitutionViaEsbCode(String esbBody) throws Exception {
        try {
            log.info("Request body: {}", esbBody);
            String verifyingBody =
                    govEsbHelper.verifyThenReturnData(esbBody, "json");

            log.info("verification here : {}", verifyingBody);

            if (verifyingBody == null || verifyingBody.isBlank()) {
                return govEsbHelper.failureResponse(
                        null,
                        "Signature verification has failed!!",
                        "json"
                );
            }

            log.info("The verified body is JSON to json {}", verifyingBody);
            JsonMapper jsonMapper = new JsonMapper();
            JsonNode esbDataNode = jsonMapper.readTree(verifyingBody);
            JsonNode esbBodyNode = esbDataNode.get("esbBody");
            // Mapping instituation with esbBody to get details
            InstituationCodeDto instituationCodeDto =
                    jsonMapper.treeToValue(
                            esbBodyNode,
                            InstituationCodeDto.class
                    );

            if (!StringUtils.hasText(instituationCodeDto.getInstitutionName())) {
                throw new IllegalArgumentException(
                        "Institution name is required"
                );
            }

            if (!StringUtils.hasText(instituationCodeDto.getEnvironment())) {
                throw new IllegalArgumentException(
                        "Environment is required"
                );
            }

            String institutionName = instituationCodeDto.getInstitutionName().trim()
                    .toUpperCase(java.util.Locale.ROOT);
            ApiEnvironment environment;
            log.info("Environment received :{}", instituationCodeDto.getEnvironment());

            try {
                environment = ApiEnvironment.valueOf(instituationCodeDto.getEnvironment().toUpperCase());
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
            apiKey.setInstitutionAbbreviation(instituationCodeDto.getInstitutionAbbreviation());
            apiKey.setSystemName(instituationCodeDto.getSystemName());
            apiKey.setEnvironment(environment);
            apiKey.setCreatedBy("SYSTEM");
            apiKey.setApiKey(CodeGenerator.generate(environment));
            apiKey.setActive(false);
            instituationCodeRepository.save(apiKey);
            // create a response body to send to producer
            ObjectNode data = jsonMapper.createObjectNode();
            data.put("Institution Name", apiKey.getInstitutionName());
            data.put("ApiKey", apiKey.getApiKey());
            data.put("message", "Institution code generated successfully, using the api key for operation");
            ObjectNode body = jsonMapper.createObjectNode();
            body.set("data", data);
            String esbResponse = jsonMapper.writeValueAsString(body);
            return govEsbHelper.successResponse(esbResponse, "json");
        } catch (Exception e) {
            return govEsbHelper.failureResponse(null, "Error filing case: " + e.getMessage(), "json");
        }
    }

    public Object approvedCode(UUID uuid) {
        return true;
    }
}
