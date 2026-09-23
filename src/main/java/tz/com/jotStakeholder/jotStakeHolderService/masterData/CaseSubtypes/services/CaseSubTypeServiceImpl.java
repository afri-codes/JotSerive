package tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.services;

import com.fasterxml.jackson.databind.JsonNode;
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
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.dto.CaseSubtypeDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.dto.CaseSubTypeResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.entities.CaseSubType;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.repository.CaseSubTypeRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.entities.CourtSubmission;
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

public class CaseSubTypeServiceImpl implements CaseSubTypeService {

    @Value("${case.subtype.url}")
    private String caseSubtypeUrl;
    private final CaseSubTypeRepository caseSubTypeRepository;
    private final RestTemplate restTemplate;
    private final GovEsbHelper5 govEsbHelper;
    private final MasterDataMapper masterDataMapper;

    @Override
//    @CacheEvict(value = "caseSubTypes", allEntries = true)
    public void fetchAndSaveCaseSubType() {

        ResponseEntity<CaseSubTypeResponseDto> responseEntity = restTemplate.getForEntity(caseSubtypeUrl, CaseSubTypeResponseDto.class);

        if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.getBody() != null) {
            List<CaseSubtypeDto> caseSubtypeDtos = responseEntity.getBody().getCase_subtypes();

            LocalDateTime now = LocalDateTime.now();

            for (CaseSubtypeDto dto : caseSubtypeDtos) {
                CaseSubType caseSubType;

                Optional<CaseSubType> existingCaseSubtype = caseSubTypeRepository.findByCaseSubtypeId(dto.getId());

                if (existingCaseSubtype.isPresent()) {

                    caseSubType = existingCaseSubtype.get();
                    caseSubType.setName(dto.getName());
                    caseSubType.setCaseRegisterId(dto.getCaseRegisterId());
                    caseSubType.setCaseCategoryId(dto.getCaseCategoryId());
                    caseSubType.setCaseSubtypeRegisterId(dto.getCaseSubtypeRegisterId());
                    caseSubType.setCode(dto.getCode());
                    caseSubType.setCaseTypeId(dto.getCaseTypeId());
                    caseSubType.setUpdatedAt(now);
                } else {
                    caseSubType = new CaseSubType();
                    caseSubType.setUuid(UUID.randomUUID());
                    caseSubType.setCaseSubtypeId(dto.getId());
                    caseSubType.setName(dto.getName());
                    caseSubType.setCaseRegisterId(dto.getCaseRegisterId());
                    caseSubType.setCaseCategoryId(dto.getCaseCategoryId());
                    caseSubType.setCaseSubtypeRegisterId(dto.getCaseSubtypeRegisterId());
                    caseSubType.setCode(dto.getCode());
                    caseSubType.setCaseTypeId(dto.getCaseTypeId());
                    caseSubType.setCreatedAt(now);
                    caseSubType.setUpdatedAt(now);
                    caseSubType.setCreatedBy("System");
                }
                caseSubTypeRepository.save(caseSubType);
            }
        } else {
            throw new RuntimeException("Failed to fetch case subtype from API. Status code: "
                    + responseEntity.getStatusCode() + ", Reason: " + responseEntity.getBody());
        }
    }

    @Override
    public String getCaseSubTypeList(String esbBody) throws Exception {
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
        Page<CaseSubType> caseSubTypes = caseSubTypeRepository.findAllByCaseRegisterId(1L,pageable);
        List<MasterDataResponseDto> details =
                caseSubTypes.stream()
                        .map(entity -> masterDataMapper.mapToResponse(
                                entity,
                                CaseSubType::getUuid,
                                CaseSubType::getName
                        ))
                        .toList();

        int currentPage = caseSubTypes.getNumber() + 1;
        Integer from = caseSubTypes.getNumberOfElements() == 0
                ? null
                : (caseSubTypes.getNumber()
                * caseSubTypes.getSize()) + 1;

        Integer to = caseSubTypes.getNumberOfElements() == 0
                ? null
                : from + caseSubTypes.getNumberOfElements() - 1;

        PaginationMeta meta = new PaginationMeta(currentPage, from, caseSubTypes.getTotalPages(), caseSubTypes.hasNext() ? currentPage + 1 : null, caseSubTypes.getSize(), to,
                caseSubTypes.getTotalElements()
        );

        MasterDataListJsonResponse response = new MasterDataListJsonResponse(details, meta);

        String jsonData = jsonMapper.writeValueAsString(response);

        log.info("The payload after write: {}", jsonData);

        String response1 = govEsbHelper.successResponse(jsonData, "json");
        log.info("To GovESB JSON: {}", response1);
        return response1;
    }


    @Override
    public CaseSubType add(CaseSubtypeDto dto) {

        LocalDateTime now = LocalDateTime.now();
        CaseSubType caseSubType = new CaseSubType(null,dto.getId(), dto.getName(),dto.getCaseRegisterId(),dto.getCaseTypeId(),dto.getCaseCategoryId(),dto.getCaseSubtypeRegisterId(), dto.getCode(),
                now, now, null);
        CaseSubType caseSubType1 = caseSubTypeRepository.save(caseSubType);
        return caseSubType1;
    }


    @Override
//    @Cacheable(value = "caseSubTypes")
    public List<MasterDataResponseDto> getAll() {
        return caseSubTypeRepository.findAll()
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
    public Optional<CaseSubType> getCourtlevelById(Long courtLevelId) {
        return Optional.empty();
    }

    @Override
    public CaseSubType deleteById(Long courtLevelId) {
        return null;
    }

    @Override
    public CaseSubType updateCourtLevel(Long courtLevelId, CaseSubtypeDto courtLevel) {
        return null;
    }


}
