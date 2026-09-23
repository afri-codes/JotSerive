package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.services;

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
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.dto.CourtSubmissionDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.dto.CourtSubmissionResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.entities.CourtSubmission;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.repository.CourtSubmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor

public class CourtSubmissionServiceImpl implements CourtSubmissionService {

    @Value("${court.submission.url}")
    private String courtSubmissionUrl;

    private final CourtSubmissionRepository courtSubmissionRepository;

    private final RestTemplate restTemplate;




    @Override
//    @CacheEvict(value = "courtSubmissions", allEntries = true)
    public void fetchAndSaveCourtSubmissions() {

        ResponseEntity<CourtSubmissionResponseDto> responseEntity = restTemplate.getForEntity(courtSubmissionUrl, CourtSubmissionResponseDto.class);

        if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.getBody() != null) {
            List<CourtSubmissionDto> courtSubmissions = responseEntity.getBody().getCourt_submissions();

            LocalDateTime now = LocalDateTime.now();

            for (CourtSubmissionDto dto : courtSubmissions) {
                CourtSubmission courtSubmission;

                Optional<CourtSubmission> existingSubmissionType = courtSubmissionRepository.findByCourtSubmissionId(dto.getId());

                if (existingSubmissionType.isPresent()) {

                    courtSubmission = existingSubmissionType.get();
                    courtSubmission.setName(dto.getName());
                    courtSubmission.setCaseRegisterId(dto.getCaseRegisterId());
                    courtSubmission.setUpdatedAt(now);
                } else {
                    courtSubmission = new CourtSubmission();
                    courtSubmission.setUuid(UUID.randomUUID());
                    courtSubmission.setCourtSubmissionId(dto.getId());
                    courtSubmission.setName(dto.getName());
                    courtSubmission.setCaseRegisterId(dto.getCaseRegisterId());
                    courtSubmission.setCreatedAt(now);
                    courtSubmission.setUpdatedAt(now);
                    courtSubmission.setCreatedBy("System");
                }
                courtSubmissionRepository.save(courtSubmission);
            }
        } else {
            throw new RuntimeException("Failed to fetch court submission from API. Status code: "
                    + responseEntity.getStatusCode() + ", Reason: " + responseEntity.getBody());
        }
    }





    @Override
    public CourtSubmission add(CourtSubmissionDto dto) {

        LocalDateTime now = LocalDateTime.now();
        CourtSubmission submissionTypes = new CourtSubmission(null,dto.getId(), dto.getName(), dto.getCaseRegisterId(),
                now, now, null);
        CourtSubmission courtSubmission = courtSubmissionRepository.save(submissionTypes);
        return courtSubmission;
    }


    @Override
//    @Cacheable(value = "courtSubmissions")
    public List<MasterDataResponseDto> getAll() {
        return courtSubmissionRepository.findAll()
                .stream()
                .map(courtSubmission -> {
                    MasterDataResponseDto dto = new MasterDataResponseDto();
                    dto.setUuid(courtSubmission.getUuid());
                    dto.setName(courtSubmission.getName());
                    return dto;
                })
                .toList();
    }

    @Override
    public Optional<CourtSubmission> getCourtlevelById(Long courtLevelId) {
        return Optional.empty();
    }

    @Override
    public CourtSubmission deleteById(Long courtLevelId) {
        return null;
    }

    @Override
    public CourtSubmission updateCourtLevel(Long courtLevelId, CourtSubmissionDto courtLevel) {
        return null;
    }




}
