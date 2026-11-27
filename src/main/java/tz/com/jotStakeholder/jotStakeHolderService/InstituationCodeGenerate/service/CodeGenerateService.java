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
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.dto.InstitutionCodeDto;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.entity.InstitutionCode;
import tz.com.jotStakeholder.jotStakeHolderService.InstituationCodeGenerate.repository.InstitutionCodeRepository;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.GovEsbHelper5;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ApiEnvironment;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;

import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class CodeGenerateService {
    private final InstitutionCodeRepository institutionCodeRepository;
    private final CodeGenerator codeGenerator;
    private final GovEsbHelper5 govEsbHelper;

    @Transactional
    public void generateInstitutionCode(InstitutionCodeDto dto) {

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

        var existing = institutionCodeRepository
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

        institutionCodeRepository.save(apiKey);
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
            String govEsbRequestId = esbDataNode.get("requestId").asText();
            JsonNode esbBodyNode = esbDataNode.get("esbBody");
            // Mapping institution with esbBody to get details
            InstitutionCodeDto institutionCodeDto =
                    jsonMapper.treeToValue(
                            esbBodyNode,
                            InstitutionCodeDto.class
                    );

            if (!StringUtils.hasText(institutionCodeDto.getInstitutionName())) {
                throw new IllegalArgumentException(
                        "Institution name is required"
                );
            }

            if (!StringUtils.hasText(institutionCodeDto.getEnvironment())) {
                throw new IllegalArgumentException(
                        "Environment is required"
                );
            }

            String institutionName = institutionCodeDto.getInstitutionName().trim()
                    .toUpperCase(java.util.Locale.ROOT);
            ApiEnvironment environment;
            log.info("Environment received :{}", institutionCodeDto.getEnvironment());

            try {
                environment = ApiEnvironment.valueOf(institutionCodeDto.getEnvironment().toUpperCase());
                log.info("3 Environment received :{}", environment);
            } catch (IllegalArgumentException ex) {
                throw new IllegalArgumentException(
                        "Invalid environment. Allowed values: DEMO, LIVE"
                );
            }

            var existing = institutionCodeRepository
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
            apiKey.setInstitutionAbbreviation(institutionCodeDto.getInstitutionAbbreviation());
            apiKey.setSystemName(institutionCodeDto.getSystemName());
            apiKey.setEnvironment(environment);
            apiKey.setCreatedBy("SYSTEM");
            apiKey.setRequestId(govEsbRequestId);
            apiKey.setApiKey(CodeGenerator.generate(environment));
            apiKey.setActive(false);
            institutionCodeRepository.save(apiKey);
            // create a response body to send to producer
            ObjectNode data = jsonMapper.createObjectNode();
            data.put("Institution Name", apiKey.getInstitutionName());
//            data.put("ApiKey", apiKey.getApiKey());
            data.put("Status", Labels.PENDING.getDisplayName());
            data.put("message", "Institution code generated successfully, wait for approval");
            ObjectNode body = jsonMapper.createObjectNode();
            body.set("data", data);
            String esbResponse = jsonMapper.writeValueAsString(body);
//            return govEsbHelper.successResponse(esbResponse, "json");
            return govEsbHelper.asyncSuccessResponse( esbResponse, govEsbRequestId,"json");
        } catch (Exception e) {
            return govEsbHelper.failureResponse(null, "Error filing case: " + e.getMessage(), "json");
        }
    }

    @Transactional
    public String approvedCode(UUID uuid) throws Exception {

        try {
            InstitutionCode institution = institutionCodeRepository.findByUuid(uuid)
                    .orElseThrow(() -> new JotException(
                            "No institution found with the UUID"
                    ));

            if (institution.isActive()) {
                throw new JotException(
                        "This institution already has an API key and it is active."
                );
            }

            institution.setActive(true);
            institution.setApprovedBy("SYSTEM");

            institutionCodeRepository.save(institution);

            // Create response body to send to producer
            JsonMapper jsonMapper = new JsonMapper();

            ObjectNode data = jsonMapper.createObjectNode();
            data.put("Institution Name", institution.getInstitutionName());
            data.put("ApiKey", institution.getApiKey());
            data.put("Status", Labels.APPROVED.getDisplayName());
            data.put("message", "Institution registration successfully approved");

            ObjectNode body = jsonMapper.createObjectNode();
            body.set("data", data);

            String requestBody = jsonMapper.writeValueAsString(body);

            // Send response to GovESB
            String esbResponse = govEsbHelper.asyncSuccessResponse(
                    requestBody,
                    institution.getRequestId(),
                    "json"
            );

            if (esbResponse == null || esbResponse.isBlank()) {
                throw new JotException("Could not verify GovESB payload signature");
            }

            JsonNode esbResponseNode = jsonMapper.readTree(esbResponse);

            // Check ESB body and success
            JsonNode esbBody = esbResponseNode.get("esbBody");
            boolean isSuccess = esbResponseNode.path("success").asBoolean(false);

            log.info("There is an esbBody here: {}", esbBody);

            if (esbBody == null || esbBody.isNull() || esbBody.isMissingNode()) {
                String message = esbResponseNode.path("message")
                        .asText("No body");

                throw new JotException(
                        "Request does not have body from institution: " + message
                );
            }

            if (!isSuccess) {
                String message = esbBody.isTextual()
                        ? esbBody.asText()
                        : esbBody.path("message").asText("unsuccessful");

                throw new JotException(
                        "Request is unsuccessful from institution: " + message
                );
            }

            return jsonMapper.writeValueAsString(esbResponse);

        } catch (Exception e) {

            return govEsbHelper.failureResponse(
                    null,
                    "Error approving institution: " + e.getMessage(),
                    "json"
            );
        }
    }

    public String approvedCode_(String esbBody) throws Exception {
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
            String govEsbRequestId = esbDataNode.get("requestId").asText();
            JsonNode esbBodyNode = esbDataNode.get("esbBody");
            UUID codeUuid = UUID.fromString(esbBodyNode.get("uuid").asText());
            InstitutionCode institution = institutionCodeRepository.findByUuid(codeUuid)
                    .orElseThrow(() -> new JotException("No institution found with the uuid"));

            institution.setActive(true);
            institution.setApprovedBy("SYSTEM");
            institutionCodeRepository.save(institution);

            // create a response body to send to producer
            ObjectNode data = jsonMapper.createObjectNode();
            data.put("Institution Name", institution.getInstitutionName());
            data.put("ApiKey", institution.getApiKey());
            data.put("Status", Labels.APPROVED.getDisplayName());
            data.put("message", "Institution registration successfully approved");
            ObjectNode body = jsonMapper.createObjectNode();
            body.set("data", data);
            String esbResponse = jsonMapper.writeValueAsString(body);
//            govEsbHelper.apiCode = institution.getRequestId();
            return govEsbHelper.asyncSuccessResponse( esbResponse, institution.getRequestId(),"json");
        } catch (Exception e) {
            return govEsbHelper.failureResponse(null, "Error filing case: " + e.getMessage(), "json");
        }
    }
}
