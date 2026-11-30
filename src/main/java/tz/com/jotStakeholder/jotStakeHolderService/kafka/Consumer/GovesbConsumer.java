package tz.com.jotStakeholder.jotStakeHolderService.kafka.Consumer;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.CivilAssignmentDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.PartyDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Adjournment;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Decision;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.CivilAssignmentRepository;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.GovEsbHelper5;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.dto.*;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.EcmsCallBacks.AdmissionStatusCallbackDto;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.EcmsCallBacks.AppealNoticeCallbackDto;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.EcmsCallBacks.AssignmentCallbackDto;


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

@Service
@Slf4j
public class GovesbConsumer {
    @Value("${pushcode.case-updates-high-court}")
    private String pushCodeUpdate;

    @Value("${pushcode.case-decision-high-court}")
    private String pushCodeDecision;

    @Value("${pushcode.coa-notice-details}")
    private String pushCodeNoticeDetails;

    @Value("${pushcode.coa-civil-updates}")
    private String pushCodeCoaCivilUpdates;

    @Value("${pushcode.coa-civil-decision}")
    private String pushCodeCoaCivilDecision;

    @Value("${pushcode.admitting-high-court}")
    private String pushCodeAdmittedHighCourt;

    @Value("${pushcode.assignment-high-court}")
    private String pushCodeAssignmentHighCourt;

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
            groupId = "stakeholder-service-group",
            containerFactory = "kafkaGovesbAdjournmentListenerContainerFactory"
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
            topics = "govesb-coa-push-update-details-topic",
            groupId = "stakeholder-service-group",
            containerFactory = "kafkaGovesbAdjournmentListenerContainerFactory"
    )
    public String pushCaseUpdatesCoa(Adjournment message) {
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

            CoaCaseUpdateDto caseUpdatesDto = new CoaCaseUpdateDto(
                    message.getNoticeReference(),
                    message.getAppealReference(),
                    "PENDING",
                    message.getCaseStageName(),
                    assignmentDtos,
                    message.getStageDate() != null
                            ? message.getStageDate().atStartOfDay()
                            : null,
                    message.getOrder()
            );

            String jsonPayload = objectMapper.writeValueAsString(caseUpdatesDto);

            log.info("Sending case update payload: {}", jsonPayload);
            log.info("Push code: {}", pushCodeCoaCivilUpdates);
            String response = govEsbHelper.pushData(
                    pushCodeCoaCivilUpdates,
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
            groupId = "stakeholder-service-group",
            containerFactory = "kafkaGovesbDecisionListenerContainerFactory"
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
                    pushCodeDecision,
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

    @KafkaListener(
            topics = "govesb-coa-push-decision-details-topic",
            groupId = "stakeholder-service-group",
            containerFactory = "kafkaGovesbDecisionListenerContainerFactory"
    )
    public String pushCaseDecisionCoa(Decision message) {
        if (message == null) {
            throw new JotException("The body must be provided");
        }
        try {

            CoaCaseDecisionDto caseDecisionDto = new CoaCaseDecisionDto(
                    message.getNoticeReference(),
                    message.getAppealReference(),
                    message.getDecisionType(),
                    message.getReferenceNumber(),
                    message.getDecisionDate() != null
                            ? LocalDate.from(message.getDecisionDate().atStartOfDay())
                            : null,
                    message.getDecision()
            );

            String jsonPayload = objectMapper.writeValueAsString(caseDecisionDto);

            log.info("Sending case decision payload: {}", jsonPayload);
            log.info("Push code: {}", pushCodeCoaCivilDecision);
            String response = govEsbHelper.pushData(
                    pushCodeCoaCivilDecision,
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

    @KafkaListener(
            topics = "govesb-coa-push-notice-details-topic",
            groupId = "stakeholder-service-group",
            containerFactory = "kafkaAppealNoticeListenerContainerFactory"
    )
    public String pushCoaNoticeDetails(AppealNoticeCallbackDto message) {
        if (message == null) {
            throw new JotException("The body must be provided");
        }
        try {
            QuasiTribunalsDetailsDto quasiTribunalsDetails = new QuasiTribunalsDetailsDto();
            TribunalsDetails tribunalsDetails = new TribunalsDetails();
            tribunalsDetails.setCaseNumber(message.getAppealNoticeData().getNoticeNo());
            tribunalsDetails.setTrialJudge("Jina la Jaji");
            tribunalsDetails.setJudgementDate(
                    message.getAppealNoticeData().getSubmissionDate() != null
                            ? message.getAppealNoticeData().getSubmissionDate().format(
                            DateTimeFormatter.ofPattern("dd/MM/yyyy")
                    ) : null
            );

            quasiTribunalsDetails.setDetails(tribunalsDetails);
            PartiesDto parties = new PartiesDto();

            List<PartyDto> complainants =
                    message.getComplainantData()
                            .stream()
                            .map(this::mapComplainant)
                            .toList();

            List<PartyDto> respondents =
                    message.getRespondentData()
                            .stream()
                            .map(this::mapRespondent)
                            .toList();

            parties.setComplainants(complainants);
            parties.setRespondents(respondents);

            CoANoticeDetailsDto coANoticeDetailsDto = new CoANoticeDetailsDto(
                    message.getAppealNoticeData().getSubmissionDate(),
                    message.getAppealNoticeData().getNoticeReference(),
                    "Mahakama",
                    quasiTribunalsDetails,
                    parties
            );


            String jsonPayload = objectMapper.writeValueAsString(coANoticeDetailsDto);

            log.info("Sending case decision payload: {}", jsonPayload);
            log.info("Push code: {}", pushCodeNoticeDetails);
            String response = govEsbHelper.pushData(
                    pushCodeNoticeDetails,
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
                    "Failed to serialize notice payload. noticeReference={}",
                    message.getAppealNoticeData().getNoticeReference(),
                    e
            );

            throw new JotException(
                    "Failed to create notice details payload"
            );

        } catch (Exception e) {

            log.error(
                    "Failed to push notice details to GovESB. noticeReference={}",
                    message.getAppealNoticeData().getNoticeReference(),
                    e
            );

            throw new JotException(
                    "Failed to push notice details to GovESB"
            );
        }
    }

    @KafkaListener(
            topics = "govesb-push-hight-court-admitted-response-topic",
            groupId = "stakeholder-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )
    public String pushAdmittingResponseHighCourt(AdmissionStatusCallbackDto message) {
        if (message == null) {
            throw new JotException("The body must be provided");
        }
        try {

            AdmittingResponseDto admittingResponseDto = new AdmittingResponseDto(
                    message.getReferenceNumber(),
                    message.getCaseReference(),
                    message.getCaseCode(),
                    message.getCaseNo(),
                    message.getStatus(),
                    message.getReason()
            );

            String jsonPayload = objectMapper.writeValueAsString(admittingResponseDto);

            log.info("Sending case admitted payload: {}", jsonPayload);
            log.info("Push code: {}", pushCodeAdmittedHighCourt);
            String response = govEsbHelper.pushData(
                    pushCodeAdmittedHighCourt,
                    jsonPayload,
                    "json"
            );

            log.info("EsbBody after pushing admitted {}", response);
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
                    "Failed to serialize admitting response. caseReference={}",
                    message.getCaseReference(),
                    e
            );

            throw new JotException(
                    "Failed to create admitting response payload"
            );

        } catch (Exception e) {

            log.error(
                    "Failed to push admitting response to GovESB. caseReference={}",
                    message.getCaseReference(),
                    e
            );

            throw new JotException(
                    "Failed to push case decision to GovESB"
            );
        }
    }

    @KafkaListener(
            topics = "govesb-push-hight-court-assignment-topic",
            groupId = "stakeholder-service-group",
            containerFactory = "kafkaAssignmentListenerContainerFactory"
    )
    public String pushAssignmentResponseHighCourt(AssignmentCallbackDto message) {

        if (message == null) {
            throw new JotException("The body must be provided");
        }
        try {
            log.info("Consumer assignment hii");
//            AssignmentAckDto assignmentDto = new AssignmentAckDto(
//                    "Hon",
//                    message.getProfileName(),
//                    message.getAssignmentData().getAssignmentDate(),
//                    true
//            );

            String jsonPayload = objectMapper.writeValueAsString(message);

            log.info("Sending case assignment payload: {}", jsonPayload);
            log.info("Push code: {}", pushCodeAssignmentHighCourt);
            String response = govEsbHelper.pushData(
                    pushCodeAssignmentHighCourt,
                    jsonPayload,
                    "json"
            );

            log.info("EsbBody after pushing admitted {}", response);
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


        } catch (Exception e) {

            log.error(
                    "Failed to push assignment to GovESB. referenceNumber={}",
                    message.getReferenceNumber(),
                    e
            );

            throw new JotException(
                    "Failed to push assignment to GovESB"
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

    private PartyDto mapComplainant(PartyDto entity) {

        PartyDto dto = new PartyDto();
        dto.setName(entity.getName());
        dto.setCountry(entity.getCountry());
        dto.setAppearedAs(entity.getAppearedAs());
        dto.setAddress(entity.getAddress());
        dto.setTelephone(entity.getTelephone());
        dto.setEmail(entity.getEmail());
        dto.setGender(entity.getGender());
        dto.setAge(entity.getAge());
        dto.setPostcode(entity.getPostcode());
        return dto;
    }

    private PartyDto mapRespondent(PartyDto entity) {

        PartyDto dto = new PartyDto();
        dto.setName(entity.getName());
        dto.setCountry(entity.getCountry());
        dto.setAppearedAs(entity.getAppearedAs());
        dto.setAddress(entity.getAddress());
        dto.setTelephone(entity.getTelephone());
        dto.setEmail(entity.getEmail());
        dto.setGender(entity.getGender());
        dto.setAge(entity.getAge());
        dto.setPostcode(entity.getPostcode());
        return dto;
    }
}
