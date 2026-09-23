package tz.com.jotStakeholder.jotStakeHolderService.masterData.Institutions.services;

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
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Institutions.dto.InstitutionDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Institutions.dto.InstitutionResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Institutions.entities.Institution;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.Institutions.repository.InstitutionRepository;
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
public class InstitutionServiceImpl implements InstitutionService{
    @Value("${institution.url}")
    private String institutionUrl;

    private final InstitutionRepository institutionRepository;
    private final RestTemplate restTemplate;
    private final GovEsbHelper5 govEsbHelper;
    private final MasterDataMapper masterDataMapper;

    @Override
    public Institution add(InstitutionDto institutionDto) {
        return null;
    }

    @Override
    public List<MasterDataResponseDto> getAll() {
        return institutionRepository.findAll()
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
    public Optional<Institution> getInstitutionById(Long institutionId) {
        return Optional.empty();
    }

    @Override
    public Institution deleteById(Long institutionId) {
        return null;
    }

    @Override
    public Institution updateInstitution(Long institutionId, InstitutionDto institutionDto) {
        return null;
    }

    @Override
    public void fetchAndSaveInstitution() {
        ResponseEntity<InstitutionResponseDto> responseEntity = restTemplate.getForEntity(institutionUrl, InstitutionResponseDto.class);

        if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.getBody() != null) {
            List<InstitutionDto> institutionDtos = responseEntity.getBody().getInstitutionDtos();

            LocalDateTime now = LocalDateTime.now();

            for (InstitutionDto dto : institutionDtos) {
                Institution institution;

                Optional<Institution> existingInstitution = institutionRepository.findById(dto.getId());

                if (existingInstitution.isPresent()) {

                    institution = existingInstitution.get();
                    institution.setName(dto.getName());
                    institution.setPhone(dto.getPhone());
                    institution.setEmail(dto.getEmail());
                    institution.setPhysicalAddress(dto.getPhysicalAddress());
                    institution.setPostalAddress(dto.getPostalAddress());
                    institution.setClientCode(dto.getClientCode());
                    institution.setUpdatedAt(now);
                    institution.setCreatedBy("System");
                } else {
                    institution = new Institution();
                    institution.setUuid(UUID.randomUUID());
                    institution.setName(dto.getName());
                    institution.setPhone(dto.getPhone());
                    institution.setEmail(dto.getEmail());
                    institution.setPhysicalAddress(dto.getPhysicalAddress());
                    institution.setPostalAddress(dto.getPostalAddress());
                    institution.setClientCode(dto.getClientCode());
                    institution.setCreatedAt(now);
                    institution.setUpdatedAt(now);
                    institution.setCreatedBy("System");
                }
                institutionRepository.save(institution);
            }
        } else {
            throw new RuntimeException("Failed to fetch institution from API. Status code: "
                    + responseEntity.getStatusCode() + ", Reason: " + responseEntity.getBody());
        }
    }

    @Override
    public String getInstitutionList(String esbBody) throws Exception {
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
        Page<Institution> institutions = institutionRepository.findAll(pageable);
        List<MasterDataResponseDto> details =
                institutions.stream()
                        .map(entity -> masterDataMapper.mapToResponse(
                                entity,
                                Institution::getUuid,
                                Institution::getName
                        ))
                        .toList();

        int currentPage = institutions.getNumber() + 1;
        Integer from = institutions.getNumberOfElements() == 0
                ? null
                : (institutions.getNumber()
                * institutions.getSize()) + 1;

        Integer to = institutions.getNumberOfElements() == 0
                ? null
                : from + institutions.getNumberOfElements() - 1;

        PaginationMeta meta = new PaginationMeta(currentPage, from, institutions.getTotalPages(), institutions.hasNext() ? currentPage + 1 : null, institutions.getSize(), to,
                institutions.getTotalElements()
        );

        MasterDataListJsonResponse response = new MasterDataListJsonResponse(details, meta);

        String jsonData = jsonMapper.writeValueAsString(response);

        log.info("The payload after write: {}", jsonData);

        String response1 = govEsbHelper.successResponse(jsonData, "json");
        log.info("To GovESB JSON: {}", response1);
        return response1;
    }
}
