package tz.com.jotStakeholder.jotStakeHolderService.masterData.Stakeholders.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.json.JsonMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.GovEsbHelper5;
import tz.com.jotStakeholder.jotStakeHolderService.config.MasterDataMapper;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Institutions.entities.Institution;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataListJsonResponse;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.MasterDataResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.PaginationMeta;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Stakeholders.dto.StakeholderDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Stakeholders.dto.StakeholderResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Stakeholders.entities.Stakeholder;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Stakeholders.repository.StakeholderRepository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class StakeholderServiceImpl implements StakeholderService{
    @Value("${stakeholder.url}")
    private String stakeholderUrl;

    private final StakeholderRepository stakeholderRepository;
    private final RestTemplate restTemplate;
    private final GovEsbHelper5 govEsbHelper;
    private final MasterDataMapper masterDataMapper;


    @Override
    public Stakeholder add(StakeholderDto stakeholderDto) {
        return null;
    }

    @Override
    public List<MasterDataResponseDto> getAll() {
        return stakeholderRepository.findAll()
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
    public Optional<Stakeholder> getStakeholderById(Long stakeholderId) {
        return Optional.empty();
    }

    @Override
    public Stakeholder deleteById(Long stakeholderId) {
        return null;
    }

    @Override
    public Stakeholder updateStakeholder(Long stakeholderId, StakeholderDto stakeholderDto) {
        return null;
    }

    @Override
    public void fetchAndSaveStakeholder() {
        ResponseEntity<StakeholderResponseDto> responseEntity = restTemplate.getForEntity(stakeholderUrl, StakeholderResponseDto.class);

        if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.getBody() != null) {
            List<StakeholderDto> stakeholderDtos = responseEntity.getBody().getStakeholderDtos();

            LocalDateTime now = LocalDateTime.now();

            for (StakeholderDto dto : stakeholderDtos) {
                Stakeholder stakeholder;

                Optional<Stakeholder> existingStakeholder = stakeholderRepository.findById(dto.getId());

                if (existingStakeholder.isPresent()) {

                    stakeholder = existingStakeholder.get();
                    stakeholder.setName(dto.getName());
                    stakeholder.setActive(true);
                    stakeholder.setEmail(dto.getEmail());
                    stakeholder.setAddress(dto.getAddress());
                    stakeholder.setDistrictId(dto.getDistrictId());
                    stakeholder.setMobile(dto.getMobile());
                    stakeholder.setRegNo(dto.getRegNo());
                    stakeholder.setTelephone(dto.getTelephone());
                    stakeholder.setUpdatedAt(now);
                    stakeholder.setCreatedBy("System");
                } else {
                    stakeholder = new Stakeholder();
                    stakeholder.setUuid(UUID.randomUUID());
                    stakeholder.setName(dto.getName());
                    stakeholder.setActive(true);
                    stakeholder.setEmail(dto.getEmail());
                    stakeholder.setAddress(dto.getAddress());
                    stakeholder.setDistrictId(dto.getDistrictId());
                    stakeholder.setMobile(dto.getMobile());
                    stakeholder.setRegNo(dto.getRegNo());
                    stakeholder.setTelephone(dto.getTelephone());
                    stakeholder.setCreatedAt(now);
                    stakeholder.setUpdatedAt(now);
                    stakeholder.setCreatedBy("System");
                }
                stakeholderRepository.save(stakeholder);
            }
        } else {
            throw new RuntimeException("Failed to fetch stakeholder from API. Status code: "
                    + responseEntity.getStatusCode() + ", Reason: " + responseEntity.getBody());
        }
    }

    @Override
    public String getStakeholderList(String esbBody) throws Exception {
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
        Page<Stakeholder> stakeholders = stakeholderRepository.findAll(pageable);
        List<MasterDataResponseDto> details =
                stakeholders.stream()
                        .map(entity -> masterDataMapper.mapToResponse(
                                entity,
                                Stakeholder::getUuid,
                                Stakeholder::getName
                        ))
                        .toList();

        int currentPage = stakeholders.getNumber() + 1;
        Integer from = stakeholders.getNumberOfElements() == 0
                ? null
                : (stakeholders.getNumber()
                * stakeholders.getSize()) + 1;

        Integer to = stakeholders.getNumberOfElements() == 0
                ? null
                : from + stakeholders.getNumberOfElements() - 1;

        PaginationMeta meta = new PaginationMeta(currentPage, from, stakeholders.getTotalPages(), stakeholders.hasNext() ? currentPage + 1 : null, stakeholders.getSize(), to,
                stakeholders.getTotalElements()
        );

        MasterDataListJsonResponse response = new MasterDataListJsonResponse(details, meta);

        String jsonData = jsonMapper.writeValueAsString(response);

        log.info("The payload after write: {}", jsonData);

        String response1 = govEsbHelper.successResponse(jsonData, "json");
        log.info("To GovESB JSON: {}", response1);
        return response1;
    }
}
