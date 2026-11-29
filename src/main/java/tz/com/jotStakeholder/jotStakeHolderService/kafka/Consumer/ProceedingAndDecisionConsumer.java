package tz.com.jotStakeholder.jotStakeHolderService.kafka.Consumer;


import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.CivilAssignment;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Decision;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.CivilAssignmentRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.DecisionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.RemarkRepository;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.EcmsCallBacks.AssignmentCallbackDto;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.EcmsCallBacks.CivilDecisionAndProceedingCallBackDto;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.producers.GovesbProducer;

import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@AllArgsConstructor
public class ProceedingAndDecisionConsumer {

    private final AdmissionRepository admissionRepository;
    private final DecisionRepository decisionRepository;
    private final GovesbProducer govesbProducer;


    @KafkaListener(
            topics = "case-proceeding-decision-topic",
            groupId = "stakeholder-service-group",
            containerFactory = "kafkaDecisionListenerContainerFactory"
    )

    @Transactional
    public void consumeCaseDecision(CivilDecisionAndProceedingCallBackDto message) {
        try {
            log.info("Received case decision: referenceNumber={}, decisionDate={}",
                    message.getReferenceNumber(),
                    message.getDecisionDate()
            );
            Optional<Admission> admission = admissionRepository.findByReferenceNumber(message.getReferenceNumber());
            if(admission.isPresent()){
              //store data in civil decision Table
                Decision decision = new Decision();
                decision.setUuid(UUID.randomUUID());
                decision.setReferenceNumber(message.getReferenceNumber());
                decision.setCaseReference(message.getCaseReference());
                decision.setDecisionDate(message.getDecisionDate());
                decision.setDecisionType(message.getDecisionType());
                decision.setDecision(message.getDecision());
                decision.setProceedings(message.getProceedings());

                decisionRepository.save(decision);
                govesbProducer.sendCaseDecisionDetails(decision);
                log.info("Updated case decision for referenceNumber={}", message.getReferenceNumber());
            } else {
                log.warn("case decision not found for referenceNumber={}", message.getReferenceNumber());
            }
        } catch (Exception e) {
            log.error("Failed to process Kafka message", e);
        }
    }
}
