package tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.services;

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
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.dto.SubmissionTypeDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.dto.SubmissionTypeResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.entities.SubmissionTypes;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.repository.SubmissionTypeRepository;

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
