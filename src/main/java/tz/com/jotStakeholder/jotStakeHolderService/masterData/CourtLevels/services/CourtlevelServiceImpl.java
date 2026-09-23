package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.services;

import com.fasterxml.jackson.core.JsonProcessingException;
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
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.GovEsbHelper;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.GovEsbHelper5;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.dto.CourtLevelDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.dto.CourtLevelResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.entities.CourtLevels;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtLevels.repository.CourtLevelRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataListJsonResponse;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;

import org.springframework.data.domain.Pageable;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.PaginationMeta;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor

public class CourtlevelServiceImpl implements CourtLevelService {

    @Value("${court.level.url}")
    private String courtLevelsUrl;

    private final CourtLevelRepository courtLevelRepository;
    private final RestTemplate restTemplate;
    private final GovEsbHelper5 govEsbHelper;
    private final ObjectMapper objectMapper;




    @Override
//    @CacheEvict(value = "courtLevels", allEntries = true)
    public void fetchAndSaveCourtLevels() {


        ResponseEntity<CourtLevelResponseDto> responseEntity = restTemplate.getForEntity(courtLevelsUrl, CourtLevelResponseDto.class);

        if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.getBody() != null) {
            List<CourtLevelDto> courtLevels = responseEntity.getBody().getCourt_levels();

            LocalDateTime now = LocalDateTime.now();

            for (CourtLevelDto dto : courtLevels) {
                CourtLevels courtLevel;

                Optional<CourtLevels> existingCourtLevel = courtLevelRepository.findByCourtLevelId(dto.getId());

                if (existingCourtLevel.isPresent()) {

                    courtLevel = existingCourtLevel.get();
                    courtLevel.setName(dto.getName());
                    courtLevel.setCode(dto.getCode());
                    courtLevel.setUpdatedAt(now);
                    log.info("Updated existing CourtLevel with ID: {}", dto.getId());
                } else {
                    courtLevel = new CourtLevels();
                    courtLevel.setUuid(UUID.randomUUID());
                    courtLevel.setCourtLevelId(dto.getId());
                    courtLevel.setName(dto.getName());
                    courtLevel.setCode(dto.getCode());
                    courtLevel.setCreatedAt(now);
                    courtLevel.setUpdatedAt(now);
                    courtLevel.setCreatedBy("System");
                    log.info("Created new CourtLevel with ID: {}", dto.getId());
                }
                courtLevelRepository.save(courtLevel);
            }
        } else {
            throw new RuntimeException("Failed to fetch court levels from API. Status code: "
                    + responseEntity.getStatusCode() + ", Reason: " + responseEntity.getBody());
        }
    }





    @Override
    public CourtLevels add(CourtLevelDto dto) {

        LocalDateTime now = LocalDateTime.now();
        CourtLevels court = new CourtLevels(null,dto.getId(), dto.getName(), dto.getCode(),
                now, now, null);
        CourtLevels courtLevel = courtLevelRepository.save(court);
        log.info("SAVED :{}", courtLevel.toString());
        return courtLevel;
    }

    @Override
//    @Cacheable(value = "courtLevels")
    public List<MasterDataResponseDto> getAll() {
        return courtLevelRepository.findAll()
                .stream()
                .map(courtLevels -> {
                    MasterDataResponseDto dto = new MasterDataResponseDto();
                    dto.setUuid(courtLevels.getUuid());
                    dto.setName(courtLevels.getName());
                    return dto;
                })
                .toList();
    }

    @Override
    public String getCourtLevelList(String esbBody) throws Exception {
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

        List<Long> courtLevelIds = List.of(16L,17L,18L,19L); //Court level allowed
        Pageable pageable = PageRequest.of(pageNumber - 1, perPage);
        Page<CourtLevels> courtLevels = courtLevelRepository.findByIdIn(courtLevelIds,pageable);
        List<MasterDataResponseDto> details =
                courtLevels.getContent()
                        .stream()
                        .map(this::mapToResponse)
                        .toList();

        int currentPage = courtLevels.getNumber() + 1;
        Integer from = courtLevels.getNumberOfElements() == 0
                ? null
                : (courtLevels.getNumber()
                * courtLevels.getSize()) + 1;

        Integer to = courtLevels.getNumberOfElements() == 0
                ? null
                : from + courtLevels.getNumberOfElements() - 1;

        PaginationMeta meta = new PaginationMeta(currentPage, from, courtLevels.getTotalPages(), courtLevels.hasNext() ? currentPage + 1 : null, courtLevels.getSize(), to,
                courtLevels.getTotalElements()
        );

        MasterDataListJsonResponse response = new MasterDataListJsonResponse(details, meta);

        String jsonData = objectMapper.writeValueAsString(response);

        log.info("The payload after write: {}", jsonData);

        String response1 = govEsbHelper.successResponse(jsonData, "json");
        log.info("To GovESB JSON: {}", response1);
        return response1;
    }

    private MasterDataResponseDto mapToResponse(
            CourtLevels courtLevel
    ) {
        return new MasterDataResponseDto(
                courtLevel.getUuid(),
                courtLevel.getName()
        );
    }


    @Override
    public Optional<CourtLevels> getCourtlevelById(Long courtLevelId) {
        return Optional.empty();
    }

    @Override
    public CourtLevels deleteById(Long courtLevelId) {
        return null;
    }

    @Override
    public CourtLevels updateCourtLevel(Long courtLevelId, CourtLevelDto courtLevel) {
        return null;
    }




}
