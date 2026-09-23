package tz.com.jotStakeholder.jotStakeHolderService.masterData.ApplicationType.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.GovEsbHelper5;
import tz.com.jotStakeholder.jotStakeHolderService.config.MasterDataMapper;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ApplicationType.dto.ApplicationTypeDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ApplicationType.dto.ApplicationTypeResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ApplicationType.entities.ApplicationType;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ApplicationType.repository.ApplicationTypeRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Institutions.entities.Institution;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataListJsonResponse;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.PaginationMeta;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ApplicationTypeServiceImpl implements ApplicationTypeService{
    @Value("${application.type.url}")
    private String applicationUrl;

    private final ApplicationTypeRepository applicationTypeRepository;
    private final RestTemplate restTemplate;
    private final GovEsbHelper5 govEsbHelper;
    private final MasterDataMapper masterDataMapper;

    @Override
    public ApplicationType add(ApplicationTypeDto applicationTypeDto) {
        return null;
    }

    @Override
    public List<MasterDataResponseDto> getAll() {
        return applicationTypeRepository.findAll()
                .stream()
                .map(caseSubType -> {
                    MasterDataResponseDto dto = new MasterDataResponseDto();
                    dto.setUuid(caseSubType.getUuid());
                    dto.setName(caseSubType.getName());
                    return dto;
                })
                .toList();
    }

    @Override
    public Optional<ApplicationType> getApplicationTypeById(Long applicationId) {
        return Optional.empty();
    }

    @Override
    public ApplicationType deleteById(Long applicationId) {
        return null;
    }

    @Override
    public ApplicationType updateApplicationType(Long applicationId, ApplicationTypeDto applicationTypeDto) {
        return null;
    }

    @Override
    public void fetchAndSaveApplicationType() {
        ResponseEntity<ApplicationTypeResponseDto> responseEntity = restTemplate.getForEntity(applicationUrl, ApplicationTypeResponseDto.class);

        if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.getBody() != null) {
            List<ApplicationTypeDto> applicationTypeDtos = responseEntity.getBody().getApplicationTypeDtos();

            LocalDateTime now = LocalDateTime.now();

            for (ApplicationTypeDto dto : applicationTypeDtos) {
                ApplicationType applicationType;

                Optional<ApplicationType> existingApplication = applicationTypeRepository.findById(dto.getId());

                if (existingApplication.isPresent()) {

                    applicationType = existingApplication.get();
                    applicationType.setName(dto.getName());
                    applicationType.setUpdatedAt(now);
                    applicationType.setCreatedBy("System");
                } else {
                    applicationType = new ApplicationType();
                    applicationType.setUuid(UUID.randomUUID());
                    applicationType.setName(dto.getName());
                    applicationType.setCreatedAt(now);
                    applicationType.setUpdatedAt(now);
                    applicationType.setCreatedBy("System");
                }
                applicationTypeRepository.save(applicationType);
            }
        } else {
            throw new RuntimeException("Failed to fetch application type from API. Status code: "
                    + responseEntity.getStatusCode() + ", Reason: " + responseEntity.getBody());
        }
    }

    @Override
    public String getApplicationTypeList(String esbBody) throws Exception {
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

        int pageNumber = esbBodyNode.get("pageNumber").asInt(1);
        int perPage = esbBodyNode.get("perPage").asInt(10);

        log.info(
                "Pagination - page: {}, perPage: {}",
                pageNumber,
                perPage
        );

        Pageable pageable = PageRequest.of(pageNumber - 1, perPage);
        Page<ApplicationType> applicationTypes = applicationTypeRepository.findAll(pageable);
        List<MasterDataResponseDto> details =
                applicationTypes.stream()
                        .map(entity -> masterDataMapper.mapToResponse(
                                entity,
                                ApplicationType::getUuid,
                                ApplicationType::getName
                        ))
                        .toList();

        int currentPage = applicationTypes.getNumber() + 1;
        Integer from = applicationTypes.getNumberOfElements() == 0
                ? null
                : (applicationTypes.getNumber()
                * applicationTypes.getSize()) + 1;

        Integer to = applicationTypes.getNumberOfElements() == 0
                ? null
                : from + applicationTypes.getNumberOfElements() - 1;

        PaginationMeta meta = new PaginationMeta(currentPage, from, applicationTypes.getTotalPages(), applicationTypes.hasNext() ? currentPage + 1 : null, applicationTypes.getSize(), to,
                applicationTypes.getTotalElements()
        );

        MasterDataListJsonResponse response = new MasterDataListJsonResponse(details, meta);

        String jsonData = jsonMapper.writeValueAsString(response);

        log.info("The payload after write: {}", jsonData);

        String response1 = govEsbHelper.successResponse(jsonData, "json");
        log.info("To GovESB JSON: {}", response1);
        return response1;
    }
}
