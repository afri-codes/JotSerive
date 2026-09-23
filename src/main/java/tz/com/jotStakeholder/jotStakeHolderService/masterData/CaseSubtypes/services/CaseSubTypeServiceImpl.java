package tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.services;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.dto.CaseSubtypeDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.dto.CaseSubTypeResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.entities.CaseSubType;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.repository.CaseSubTypeRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;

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
