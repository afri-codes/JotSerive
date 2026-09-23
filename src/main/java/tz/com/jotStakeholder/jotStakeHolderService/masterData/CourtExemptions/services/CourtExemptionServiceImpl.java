package tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.services;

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
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CaseSubtypes.entities.CaseSubType;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.dto.CourtExemptionDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.dto.CourtExemptionResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.entities.CourtExemption;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtExemptions.repository.CourtExemptionRepository;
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

public class CourtExemptionServiceImpl implements CourtExemptionService {

    @Value("${court.exemption.url}")
    private String courtExemptionUrl;
    private final CourtExemptionRepository courtExemptionRepository;
    private final RestTemplate restTemplate;
    private final GovEsbHelper5 govEsbHelper;
    private final MasterDataMapper masterDataMapper;


    @Override
//    @CacheEvict(value = "courtExemptions", allEntries = true)
    public void fetchAndSaveCourtExemptions() {

        ResponseEntity<CourtExemptionResponseDto> responseEntity = restTemplate.getForEntity(courtExemptionUrl, CourtExemptionResponseDto.class);

        if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.getBody() != null) {
            List<CourtExemptionDto> courtExemptions = responseEntity.getBody().getExemptions();

            LocalDateTime now = LocalDateTime.now();

            for (CourtExemptionDto dto : courtExemptions) {
                CourtExemption courtExemption;

                Optional<CourtExemption> existingCourtExemption = courtExemptionRepository.findByCourtExemptionId(dto.getId());

                if (existingCourtExemption.isPresent()) {

                    courtExemption = existingCourtExemption.get();
                    courtExemption.setName(dto.getName());
                    courtExemption.setCaseRegisterId(dto.getCaseRegisterId());
                    courtExemption.setUpdatedAt(now);
                } else {
                    courtExemption = new CourtExemption();
                    courtExemption.setUuid(UUID.randomUUID());
                    courtExemption.setCourtExemptionId(dto.getId());
                    courtExemption.setName(dto.getName());
                    courtExemption.setCaseRegisterId(dto.getCaseRegisterId());
                    courtExemption.setCreatedAt(now);
                    courtExemption.setUpdatedAt(now);
                    courtExemption.setCreatedBy("System");
                }
                courtExemptionRepository.save(courtExemption);
            }
        } else {
            throw new RuntimeException("Failed to fetch court exemption from API. Status code: "
                    + responseEntity.getStatusCode() + ", Reason: " + responseEntity.getBody());
        }
    }

    @Override
    public String getCourtExemptionList(String esbBody) throws Exception {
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
        Page<CourtExemption> courtExemptions = courtExemptionRepository.findAllByCaseRegisterId(1L,pageable);
        List<MasterDataResponseDto> details =
                courtExemptions.stream()
                        .map(entity -> masterDataMapper.mapToResponse(
                                entity,
                                CourtExemption::getUuid,
                                CourtExemption::getName
                        ))
                        .toList();

        int currentPage = courtExemptions.getNumber() + 1;
        Integer from = courtExemptions.getNumberOfElements() == 0
                ? null
                : (courtExemptions.getNumber()
                * courtExemptions.getSize()) + 1;

        Integer to = courtExemptions.getNumberOfElements() == 0
                ? null
                : from + courtExemptions.getNumberOfElements() - 1;

        PaginationMeta meta = new PaginationMeta(currentPage, from, courtExemptions.getTotalPages(), courtExemptions.hasNext() ? currentPage + 1 : null, courtExemptions.getSize(), to,
                courtExemptions.getTotalElements()
        );

        MasterDataListJsonResponse response = new MasterDataListJsonResponse(details, meta);

        String jsonData = jsonMapper.writeValueAsString(response);

        log.info("The payload after write: {}", jsonData);

        String response1 = govEsbHelper.successResponse(jsonData, "json");
        log.info("To GovESB JSON: {}", response1);
        return response1;
    }


    @Override
    public CourtExemption add(CourtExemptionDto dto) {

        LocalDateTime now = LocalDateTime.now();
        CourtExemption courtExemption = new CourtExemption(null,dto.getId(), dto.getName(), dto.getCaseRegisterId(),
                now, now, null);
        CourtExemption courtSubmission = courtExemptionRepository.save(courtExemption);
        return courtSubmission;
    }

    @Override
//    @Cacheable(value = "courtExemptions")
    public List<MasterDataResponseDto> getAll() {
        return courtExemptionRepository.findAll()
                .stream()
                .map(courtExemption -> {
                    MasterDataResponseDto dto = new MasterDataResponseDto();
                    dto.setUuid(courtExemption.getUuid());
                    dto.setName(courtExemption.getName());
                    return dto;
                })
                .toList();
    }

    @Override
    public Optional<CourtExemption> getCourtlevelById(Long courtLevelId) {
        return Optional.empty();
    }

    @Override
    public CourtExemption deleteById(Long courtLevelId) {
        return null;
    }

    @Override
    public CourtExemption updateCourtLevel(Long courtLevelId, CourtExemptionDto courtLevel) {
        return null;
    }




}
