package tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.json.JsonMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.GovEsbHelper5;
import tz.com.jotStakeholder.jotStakeHolderService.config.MasterDataMapper;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataListJsonResponse;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.PaginationMeta;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.dto.SubmissionTypeDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.dto.SubmissionTypeResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.entities.SubmissionTypes;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.repository.SubmissionTypeRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.entities.Court;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor

public class SubmissionTypeServiceImpl implements SubmissionTypeService {

    @Value("${case.submission.type.url}")
    private String submissionTypeUrl;

    private final SubmissionTypeRepository submissionTypeRepository;
    private final RestTemplate restTemplate;
    private final GovEsbHelper5 govEsbHelper;
    private final MasterDataMapper masterDataMapper;

    @Override
//    @CacheEvict(value = "submissionTypes", allEntries = true)
    public void fetchAndSaveSubmissionTypes() {

        ResponseEntity<SubmissionTypeResponseDto> responseEntity = restTemplate.getForEntity(submissionTypeUrl, SubmissionTypeResponseDto.class);

        if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.getBody() != null) {
            List<SubmissionTypeDto> submissionTypes = responseEntity.getBody().getSubmission_types();

            LocalDateTime now = LocalDateTime.now();

            for (SubmissionTypeDto dto : submissionTypes) {
                SubmissionTypes submissionTypes1;

                Optional<SubmissionTypes> existingSubmissionType = submissionTypeRepository.findBySubmissionTypeId(dto.getId());

                if (existingSubmissionType.isPresent()) {

                    submissionTypes1 = existingSubmissionType.get();
                    submissionTypes1.setName(dto.getName());
                    submissionTypes1.setCaseRegisterId(dto.getCaseRegisterId());
                    submissionTypes1.setDescription(dto.getDescription());
                    submissionTypes1.setUpdatedAt(now);
                } else {
                    submissionTypes1 = new SubmissionTypes();
                    submissionTypes1.setUuid(UUID.randomUUID());
                    submissionTypes1.setSubmissionTypeId(dto.getId());
                    submissionTypes1.setName(dto.getName());
                    submissionTypes1.setCaseRegisterId(dto.getCaseRegisterId());
                    submissionTypes1.setDescription(dto.getDescription());
                    submissionTypes1.setCreatedAt(now);
                    submissionTypes1.setUpdatedAt(now);
                    submissionTypes1.setCreatedBy("System");
                }
                submissionTypeRepository.save(submissionTypes1);
            }
        } else {
            throw new RuntimeException("Failed to fetch submission type from API. Status code: "
                    + responseEntity.getStatusCode() + ", Reason: " + responseEntity.getBody());
        }
    }

    @Override
    public String getAllSubmissionTypes(String esbBody) throws Exception {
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
        Page<SubmissionTypes> submissionTypes = submissionTypeRepository.findAllByCaseRegisterId(1L,pageable);
        List<MasterDataResponseDto> details =
                submissionTypes.stream()
                        .map(entity -> masterDataMapper.mapToResponse(
                                entity,
                                SubmissionTypes::getUuid,
                                SubmissionTypes::getName
                        ))
                        .toList();

        int currentPage = submissionTypes.getNumber() + 1;
        Integer from = submissionTypes.getNumberOfElements() == 0
                ? null
                : (submissionTypes.getNumber()
                * submissionTypes.getSize()) + 1;

        Integer to = submissionTypes.getNumberOfElements() == 0
                ? null
                : from + submissionTypes.getNumberOfElements() - 1;

        PaginationMeta meta = new PaginationMeta(currentPage, from, submissionTypes.getTotalPages(), submissionTypes.hasNext() ? currentPage + 1 : null, submissionTypes.getSize(), to,
                submissionTypes.getTotalElements()
        );

        MasterDataListJsonResponse response = new MasterDataListJsonResponse(details, meta);

        String jsonData = jsonMapper.writeValueAsString(response);

        log.info("The payload after write: {}", jsonData);

        String response1 = govEsbHelper.successResponse(jsonData, "json");
        log.info("To GovESB JSON: {}", response1);
        return response1;
    }



    @Override
    public SubmissionTypes add(SubmissionTypeDto dto) {

        LocalDateTime now = LocalDateTime.now();
        SubmissionTypes submissionTypes = new SubmissionTypes(null,dto.getId(), dto.getName(), dto.getDescription(), dto.getCaseRegisterId(),
                now, now, null);
        SubmissionTypes submissionTypes1 = submissionTypeRepository.save(submissionTypes);
        return submissionTypes1;
    }


    @Override
//    @Cacheable(value = "submissionTypes")
    public List<MasterDataResponseDto> getAll() {
        return submissionTypeRepository.findAll()
                .stream()
                .map(submissionTypes -> {
                    MasterDataResponseDto dto = new MasterDataResponseDto();
                    dto.setUuid(submissionTypes.getUuid());
                    dto.setName(submissionTypes.getName());
                    return dto;
                })
                .toList();
    }

    @Override
    public Optional<SubmissionTypes> getCourtlevelById(Long courtLevelId) {
        return Optional.empty();
    }

    @Override
    public SubmissionTypes deleteById(Long courtLevelId) {
        return null;
    }

    @Override
    public SubmissionTypes updateCourtLevel(Long courtLevelId, SubmissionTypeDto courtLevel) {
        return null;
    }




}
