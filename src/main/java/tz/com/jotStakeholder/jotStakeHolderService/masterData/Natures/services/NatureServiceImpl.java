package tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.services;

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
import tz.com.jotStakeholder.jotStakeHolderService.masterData.CourtSubmission.entities.CourtSubmission;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataListJsonResponse;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.dto.NatureDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.dto.NatureResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.entities.Nature;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Natures.repository.NatureRepository;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.PaginationMeta;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor

public class NatureServiceImpl implements NatureService {

    @Value("${case.nature.url}")
    private String courtNatureUrl;

    private final NatureRepository natureRepository;
    private final RestTemplate restTemplate;
    private final GovEsbHelper5 govEsbHelper;
    private final MasterDataMapper masterDataMapper;


    @Override
//    @CacheEvict(value = "naturesCache", allEntries = true)
    public void fetchAndSaveNature() {

        ResponseEntity<NatureResponseDto> responseEntity = restTemplate.getForEntity(courtNatureUrl, NatureResponseDto.class);

        if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.getBody() != null) {
            List<NatureDto> natureDtos = responseEntity.getBody().getCase_natures();

            LocalDateTime now = LocalDateTime.now();

            for (NatureDto dto : natureDtos) {
                Nature nature;

                Optional<Nature> existingNature = natureRepository.findByNatureId(dto.getId());

                if (existingNature.isPresent()) {

                    nature = existingNature.get();
                    nature.setName(dto.getName());
                    nature.setCaseRegisterId(dto.getCaseRegisterId());
                    nature.setUpdatedAt(now);
                } else {
                    nature = new Nature();
                    nature.setUuid(UUID.randomUUID());
                    nature.setNatureId(dto.getId());
                    nature.setName(dto.getName());
                    nature.setCaseRegisterId(dto.getCaseRegisterId());
                    nature.setCreatedAt(now);
                    nature.setUpdatedAt(now);
                    nature.setCreatedBy("System");
                }
                natureRepository.save(nature);
            }
        } else {
            throw new RuntimeException("Failed to fetch court exemption from API. Status code: "
                    + responseEntity.getStatusCode() + ", Reason: " + responseEntity.getBody());
        }
    }

    @Override
    public String getAllCaseNature(String esbBody) throws Exception {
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
        Page<Nature> natures = natureRepository.findAllByCaseRegisterId(1L,pageable);
        List<MasterDataResponseDto> details =
                natures.stream()
                        .map(entity -> masterDataMapper.mapToResponse(
                                entity,
                                Nature::getUuid,
                                Nature::getName
                        ))
                        .toList();

        int currentPage = natures.getNumber() + 1;
        Integer from = natures.getNumberOfElements() == 0
                ? null
                : (natures.getNumber()
                * natures.getSize()) + 1;

        Integer to = natures.getNumberOfElements() == 0
                ? null
                : from + natures.getNumberOfElements() - 1;

        PaginationMeta meta = new PaginationMeta(currentPage, from, natures.getTotalPages(), natures.hasNext() ? currentPage + 1 : null, natures.getSize(), to,
                natures.getTotalElements()
        );

        MasterDataListJsonResponse response = new MasterDataListJsonResponse(details, meta);

        String jsonData = jsonMapper.writeValueAsString(response);

        log.info("The payload after write: {}", jsonData);

        String response1 = govEsbHelper.successResponse(jsonData, "json");
        log.info("To GovESB JSON: {}", response1);
        return response1;
    }


    @Override
    public Nature add(NatureDto dto) {
        LocalDateTime now = LocalDateTime.now();
        Nature nature = new Nature(null,dto.getId(), dto.getName(), dto.getCaseRegisterId(),
                now, now, null);
        Nature nature1 = natureRepository.save(nature);
        return nature1;
    }

    @Override
//    @Cacheable(value = "naturesCache")
    public List<MasterDataResponseDto> getAll() {
        return natureRepository.findAll()
                .stream()
                .map(nature -> {
                    MasterDataResponseDto dto = new MasterDataResponseDto();
                    dto.setUuid(nature.getUuid());
                    dto.setName(nature.getName());
                    return dto;
                })
                .toList();
    }

    @Override
    public Optional<Nature> getCourtlevelById(Long courtLevelId) {
        return Optional.empty();
    }

    @Override
    public Nature deleteById(Long courtLevelId) {
        return null;
    }

    @Override
    public Nature updateCourtLevel(Long courtLevelId, NatureDto courtLevel) {
        return null;
    }




}
