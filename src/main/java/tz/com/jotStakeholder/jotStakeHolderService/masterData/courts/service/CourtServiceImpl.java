package tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.service;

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
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.GovEsbHelper5;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.entities.CourtLevels;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataListJsonResponse;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.PaginationMeta;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.dto.CourtDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.dto.CourtResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.entities.Court;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.courts.repository.CourtRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor

public class CourtServiceImpl implements CourtService {

    @Value("${courts.url}")
    private String courtsUrl;

    private final CourtRepository courtRepository;
    private final RestTemplate restTemplate;
    private final GovEsbHelper5 govEsbHelper;
    private final ObjectMapper objectMapper;

    @Transactional
    @Override
//    @CacheEvict(value = "courts", allEntries = true)
    public void addCourt() {
        ResponseEntity<CourtResponseDto> responseEntity = restTemplate.getForEntity(courtsUrl, CourtResponseDto.class);

        if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.getBody() != null) {
            List<CourtDto> courts = responseEntity.getBody().getCourts();
            log.info("Court Data Fetched: {}", courts);

            LocalDateTime now = LocalDateTime.now();

            for (CourtDto dto : courts) {
                Court court; // Declare the court variable

                Optional<Court> existingCourt = courtRepository.findByCourtId(dto.getId());

                if (existingCourt.isPresent()) {
                    // Update the existing court if found
                    court = existingCourt.get(); // Get the existing court
                    court.setName(dto.getName());
                    court.setCode(dto.getCode());
                    court.setCourtLevelId(dto.getCourtLevelId());
                    court.setDisplayName(dto.getDisplayName());
                    court.setDistrictId(dto.getDistrictId());
                    court.setSubSpCode(dto.getSubSpCode());
                    court.setWardId(dto.getWardId());
                    court.setZoneId(dto.getZoneId());
                    court.setActive(dto.getActive());
                    court.setUpdatedAt(now); // Update the timestamp
                } else {

                    court = new Court();
                    court.setUuid(UUID.randomUUID());
                    court.setCourtId(dto.getId());
                    court.setName(dto.getName());
                    court.setCode(dto.getCode());
                    court.setCourtLevelId(dto.getCourtLevelId());
                    court.setDisplayName(dto.getDisplayName());
                    court.setDistrictId(dto.getDistrictId());
                    court.setSubSpCode(dto.getSubSpCode());
                    court.setWardId(dto.getWardId());
                    court.setZoneId(dto.getZoneId());
                    court.setActive(dto.getActive());
                    court.setCreatedAt(now); // Set creation timestamp
                    court.setUpdatedAt(now); // Set update timestamp
                    court.setDeletedAt(null); // Initialize deletedAt to null
                    court.setCreatedBy("System"); // Set createdBy to "System"
                }
                courtRepository.save(court);
            }
        } else {
            // Throw a more detailed exception with status and reason
            throw new RuntimeException("Failed to fetch court from API. Status code: "
                    + responseEntity.getStatusCode() + ", Reason: " + responseEntity.getBody());
        }
    }

    @Override
//    @Cacheable(value = "courts")
    public List<MasterDataResponseDto> getAll() {
        return courtRepository.findAll()
                .stream()
                .map(court -> {
                    MasterDataResponseDto dto = new MasterDataResponseDto();
                    dto.setUuid(court.getUuid());
                    dto.setName(court.getName());
                    return dto;
                })
                .toList();
    }

    @Override
    public String getCourtList(String esbBody) throws Exception {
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

        List<Long> courtLevelIds = List.of(2L,3L,4L,5L); //Court level allowed
        Pageable pageable = PageRequest.of(pageNumber - 1, perPage);
        Page<Court> courts = courtRepository.findByCourtLevelIdIn(courtLevelIds,pageable);
        List<MasterDataResponseDto> details =
                courts.getContent()
                        .stream()
                        .map(this::mapToResponse)
                        .toList();

        int currentPage = courts.getNumber() + 1;
        Integer from = courts.getNumberOfElements() == 0
                ? null
                : (courts.getNumber()
                * courts.getSize()) + 1;

        Integer to = courts.getNumberOfElements() == 0
                ? null
                : from + courts.getNumberOfElements() - 1;

        PaginationMeta meta = new PaginationMeta(currentPage, from, courts.getTotalPages(), courts.hasNext() ? currentPage + 1 : null, courts.getSize(), to,
                courts.getTotalElements()
        );

        MasterDataListJsonResponse response = new MasterDataListJsonResponse(details, meta);

        String jsonData = objectMapper.writeValueAsString(response);

        log.info("The payload after write: {}", jsonData);

        String response1 = govEsbHelper.successResponse(jsonData, "json");
        log.info("To GovESB JSON: {}", response1);
        return response1;
    }

    private MasterDataResponseDto mapToResponse(Court court) {
        return new MasterDataResponseDto(
                court.getUuid(),
                court.getName()
        );
    }

}
