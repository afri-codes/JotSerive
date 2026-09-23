package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.services;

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
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.dto.CourtSubmissionDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.dto.CourtSubmissionResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.entities.CourtSubmission;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.repository.CourtSubmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataListJsonResponse;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.PaginationMeta;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.SubmissionTypes.entities.SubmissionTypes;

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
    private final GovEsbHelper5 govEsbHelper;
    private final MasterDataMapper masterDataMapper;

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
    public String getAllCourtSubmission(String esbBody) throws Exception {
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
        Page<CourtSubmission> courtSubmissions = courtSubmissionRepository.findAllByCaseRegisterId(1L,pageable);
        List<MasterDataResponseDto> details =
                courtSubmissions.stream()
                        .map(entity -> masterDataMapper.mapToResponse(
                                entity,
                                CourtSubmission::getUuid,
                                CourtSubmission::getName
                        ))
                        .toList();

        int currentPage = courtSubmissions.getNumber() + 1;
        Integer from = courtSubmissions.getNumberOfElements() == 0
                ? null
                : (courtSubmissions.getNumber()
                * courtSubmissions.getSize()) + 1;

        Integer to = courtSubmissions.getNumberOfElements() == 0
                ? null
                : from + courtSubmissions.getNumberOfElements() - 1;

        PaginationMeta meta = new PaginationMeta(currentPage, from, courtSubmissions.getTotalPages(), courtSubmissions.hasNext() ? currentPage + 1 : null, courtSubmissions.getSize(), to,
                courtSubmissions.getTotalElements()
        );

        MasterDataListJsonResponse response = new MasterDataListJsonResponse(details, meta);

        String jsonData = jsonMapper.writeValueAsString(response);

        log.info("The payload after write: {}", jsonData);

        String response1 = govEsbHelper.successResponse(jsonData, "json");
        log.info("To GovESB JSON: {}", response1);
        return response1;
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
