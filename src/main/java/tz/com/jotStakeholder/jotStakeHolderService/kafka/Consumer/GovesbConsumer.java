package tz.com.jotStakeholder.jotStakeHolderService.kafka.Consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.CivilAssignmentDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Adjournment;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Decision;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.CivilAssignmentRepository;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.GovEsbHelper5;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.dto.AssignmentDto;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.dto.CaseDecisionDto;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.dto.CaseUpdatesDto;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;

import java.time.LocalDate;
import java.util.List;

@Service
@Slf4j
public class GovesbConsumer {
    @Value("${pushcode.case-updates-high-court}")
    private String pushCodeUpdate;

    @Value("${pushcode.case-decision-high-court}")
    private String pushCodeDecision;
    private final GovEsbHelper5 govEsbHelper;
    private final CivilAssignmentRepository civilAssignmentRepository;
    private final ObjectMapper objectMapper;

    public GovesbConsumer(GovEsbHelper5 govEsbHelper, CivilAssignmentRepository civilAssignmentRepository, ObjectMapper objectMapper) {
        this.govEsbHelper = govEsbHelper;
        this.civilAssignmentRepository = civilAssignmentRepository;
        this.objectMapper = objectMapper;
    }

    @KafkaListener(
            topics = "govesb-push-update-topic",
            groupId = "stakeholder-service-group"
    )
    public String pushCaseUpdatesHighCourt(Adjournment message) {
        if (message == null) {
            throw new JotException("The body must be provided");
        }
        try {

            List<CivilAssignmentDto> civilAssignmentDtos =
                    civilAssignmentRepository.findByCaseReference(
                            message.getCaseReference()
                    );

            List<AssignmentDto> assignmentDtos =
                    civilAssignmentDtos.stream()
                            .map(this::mapToAssignmentDto)
                            .toList();

            CaseUpdatesDto caseUpdatesDto = new CaseUpdatesDto(
                    message.getCaseReference(),
                    message.getCaseReference(),
                    message.getCaseStageName(),
                    assignmentDtos,
                    message.getStageDate() != null
                            ? message.getStageDate().atStartOfDay()
                            : null,
                    message.getOrder()
            );

            String jsonPayload = objectMapper.writeValueAsString(caseUpdatesDto);

            log.info("Sending case update payload: {}", jsonPayload);
            log.info("Push code: {}", pushCodeUpdate);
            String response = govEsbHelper.pushData(
                    pushCodeUpdate,
                    jsonPayload,
                    "json"
            );

            if (response == null || response.isBlank()) {
                throw new JotException(
                        "No response received from GovESB"
                );
            }

            JsonNode root = objectMapper.readTree(response);
            boolean success = root.get("success").asBoolean(false);
            if (!success) {
                throw new JotException(
                        root.get("message").asText(
                                "GovESB request failed"
                        )
                );
            }

            JsonNode esbBody = root.get("esbBody");
            if (!esbBody.isArray() || esbBody.isEmpty()) {
                throw new JotException(
                        "Invalid response received from GovESB"
                );
            }

            JsonNode firstResponse = esbBody.get(0);
            JsonNode responseNode = firstResponse.get("response");
            boolean responseSuccess = responseNode.get("success").asBoolean(false);

            if (!responseSuccess) {
                String message_ = responseNode.get("esbBody").asText("GovESB response failed");
                throw new JotException(message_);
            }

            log.info(
                    "GovESB request successful. requestId={}, apiCode={}",
                    firstResponse.get("requestId").asText(),
                    firstResponse.get("apiCode").asText()
            );

            return response;


        } catch (JsonProcessingException e) {

            log.error(
                    "Failed to serialize case update payload. caseReference={}",
                    message.getCaseReference(),
                    e
            );

            throw new JotException(
                    "Failed to create case update payload"
            );

        } catch (Exception e) {

            log.error(
                    "Failed to push case update to GovESB. caseReference={}",
                    message.getCaseReference(),
                    e
            );

            throw new JotException(
                    "Failed to push case update to GovESB"
            );
        }
    }


    @KafkaListener(
            topics = "govesb-push-decision-proceeding-topic",
            groupId = "stakeholder-service-group"
    )
    public String pushCaseDecisionHighCourt(Decision message) {
        if (message == null) {
            throw new JotException("The body must be provided");
        }
        try {

            CaseDecisionDto caseDecisionDto = new CaseDecisionDto(
                    message.getCaseReference(),
                    message.getDecisionType(),
                    message.getReferenceNumber(),
                    message.getDecisionDate() != null
                            ? LocalDate.from(message.getDecisionDate().atStartOfDay())
                            : null,
                    message.getDecision(),
                    message.getProceedings()
            );

            String jsonPayload = objectMapper.writeValueAsString(caseDecisionDto);

            log.info("Sending case decision payload: {}", jsonPayload);
            log.info("Push code: {}", pushCodeDecision);
            String response = govEsbHelper.pushData(
                    pushCodeUpdate,
                    jsonPayload,
                    "json"
            );

            if (response == null || response.isBlank()) {
                throw new JotException(
                        "No response received from GovESB"
                );
            }

            JsonNode root = objectMapper.readTree(response);
            boolean success = root.get("success").asBoolean(false);
            if (!success) {
                throw new JotException(
                        root.get("message").asText(
                                "GovESB request failed"
                        )
                );
            }

            JsonNode esbBody = root.get("esbBody");
            if (!esbBody.isArray() || esbBody.isEmpty()) {
                throw new JotException(
                        "Invalid response received from GovESB"
                );
            }

            JsonNode firstResponse = esbBody.get(0);
            JsonNode responseNode = firstResponse.get("response");
            boolean responseSuccess = responseNode.get("success").asBoolean(false);

            if (!responseSuccess) {
                String message_ = responseNode.get("esbBody").asText("GovESB response failed");
                throw new JotException(message_);
            }

            log.info(
                    "GovESB request successful. requestId={}, apiCode={}",
                    firstResponse.get("requestId").asText(),
                    firstResponse.get("apiCode").asText()
            );

            return response;


        } catch (JsonProcessingException e) {

            log.error(
                    "Failed to serialize case decision payload. caseReference={}",
                    message.getCaseReference(),
                    e
            );

            throw new JotException(
                    "Failed to create case decision payload"
            );

        } catch (Exception e) {

            log.error(
                    "Failed to push case decision to GovESB. caseReference={}",
                    message.getCaseReference(),
                    e
            );

            throw new JotException(
                    "Failed to push case decision to GovESB"
            );
        }
    }

    private AssignmentDto mapToAssignmentDto(
            CivilAssignmentDto assignment
    ) {
        AssignmentDto dto = new AssignmentDto();

        dto.setTitle("Title");
        dto.setName(assignment.getAssignedTo());
        dto.setAssignmentDate(assignment.getAssignmentDate());
        dto.setStatus(assignment.getStatus());
        return dto;
    }
}
