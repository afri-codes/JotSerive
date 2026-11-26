package tz.com.jotStakeholder.jotStakeHolderService.masterData.ExecutionMode.services;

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
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ExecutionMode.dto.ExecutionModeDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ExecutionMode.dto.ExecutionModeResponseDto;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ExecutionMode.entities.ExecutionMode;
import tz.com.jotStakeholder.jotStakeHolderService.masterData.ExecutionMode.repository.ExecutionModeRepository;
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

public class ExecutionModeServiceImpl implements ExecutionModeService {

    @Value("${execution.mode.url}")
    private String executionModeUrl;

    private final ExecutionModeRepository executionModeRepository;
    private final RestTemplate restTemplate;
    private final GovEsbHelper5 govEsbHelper;
    private final MasterDataMapper masterDataMapper;

    @Override
    public void fetchAndSaveExecutionMode() {

        ResponseEntity<ExecutionModeResponseDto> responseEntity = restTemplate.getForEntity(executionModeUrl, ExecutionModeResponseDto.class);

        if (responseEntity.getStatusCode() == HttpStatus.OK && responseEntity.getBody() != null) {
            List<ExecutionModeDto> executionMode = responseEntity.getBody().getExecution_mode();

            LocalDateTime now = LocalDateTime.now();

            for (ExecutionModeDto dto : executionMode) {
                ExecutionMode executionMode1;

                Optional<ExecutionMode> existingSubmissionType = executionModeRepository.findByExecutionModeId(dto.getId());

                if (existingSubmissionType.isPresent()) {

                    executionMode1 = existingSubmissionType.get();
                    executionMode1.setName(dto.getName());
                    executionMode1.setCaseRegisterId(dto.getCaseRegisterId());
                    executionMode1.setUpdatedAt(now);
                } else {
                    executionMode1 = new ExecutionMode(null, dto.getName(), dto.getCaseRegisterId(), now, now, null);
                    executionMode1.setUuid(UUID.randomUUID());
                    executionMode1.setName(dto.getName());
                    executionMode1.setCaseRegisterId(dto.getCaseRegisterId());
                    executionMode1.setCreatedAt(now);
                    executionMode1.setUpdatedAt(now);
                    executionMode1.setCreatedBy("System");
                }
                executionModeRepository.save(executionMode1);
            }
        } else {
            throw new RuntimeException("Failed to fetch execution from API. Status code: "
                    + responseEntity.getStatusCode() + ", Reason: " + responseEntity.getBody());
        }
    }

    @Override
    public String getAllExecutionMode(String esbBody) throws Exception {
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
        Page<ExecutionMode> executionModes = executionModeRepository.findAllByCaseRegisterId(1L,pageable);
        List<MasterDataResponseDto> details =
                executionModes.stream()
                        .map(entity -> masterDataMapper.mapToResponse(
                                entity,
                                ExecutionMode::getUuid,
                                ExecutionMode::getName
                        ))
                        .toList();

        int currentPage = executionModes.getNumber() + 1;
        Integer from = executionModes.getNumberOfElements() == 0
                ? null
                : (executionModes.getNumber()
                * executionModes.getSize()) + 1;

        Integer to = executionModes.getNumberOfElements() == 0
                ? null
                : from + executionModes.getNumberOfElements() - 1;

        PaginationMeta meta = new PaginationMeta(currentPage, from, executionModes.getTotalPages(), executionModes.hasNext() ? currentPage + 1 : null, executionModes.getSize(), to,
                executionModes.getTotalElements()
        );

        MasterDataListJsonResponse response = new MasterDataListJsonResponse(details, meta);

        String jsonData = jsonMapper.writeValueAsString(response);

        log.info("The payload after write: {}", jsonData);

        String response1 = govEsbHelper.successResponse(jsonData, "json");
        log.info("To GovESB JSON: {}", response1);
        return response1;
    }


    @Override
    public ExecutionMode add(ExecutionModeDto dto) {

        LocalDateTime now = LocalDateTime.now();
        ExecutionMode executionMode = new ExecutionMode(null, dto.getName(), dto.getCaseRegisterId(),
                now, now, null);
        ExecutionMode executionModes = executionModeRepository.save(executionMode);
        return executionModes;
    }


    @Override
    public List<MasterDataResponseDto> getAll() {
        return executionModeRepository.findAll()
                .stream()
                .map(executionMode -> {
                    MasterDataResponseDto dto = new MasterDataResponseDto();
                    dto.setUuid(executionMode.getUuid());
                    dto.setName(executionMode.getName());
                    return dto;
                })
                .toList();
    }

    @Override
    public Optional<ExecutionMode> getExecutionModeById(Long courtLevelId) {
        return Optional.empty();
    }

    @Override
    public ExecutionMode deleteById(Long executionModeId) {
        return null;
    }

    @Override
    public ExecutionMode updateCourtLevel(Long executionModeId, ExecutionModeDto courtLevel) {
        return null;
    }




}
