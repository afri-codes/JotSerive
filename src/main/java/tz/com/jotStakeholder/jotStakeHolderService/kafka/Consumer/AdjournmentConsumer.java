package tz.com.jotStakeholder.jotStakeHolderService.kafka.Consumer;


import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Adjournment;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdjournmentRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.CivilAssignmentRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.RemarkRepository;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.EcmsCallBacks.AdjournmentCallbackDto;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.producers.GovesbProducer;

import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@AllArgsConstructor
public class AdjournmentConsumer {

    private final AdmissionRepository admissionRepository;
    private final AdjournmentRepository adjournmentRepository;
    private final GovesbProducer govesbProducer;


    @KafkaListener(
            topics = "case-adjournments-topic",
            groupId = "stakeholder-service-group",
            containerFactory = "kafkaAdjournmentListenerContainerFactory"
    )
    @Transactional
    public void consumeAdjourmentCase(AdjournmentCallbackDto message) {
        try {
            log.info("Received adjourned case: referenceNumber={}, assignmentData={}",
                    message.getReferenceNumber(),
                    message.getAdjournmentData()
            );
            Optional<Admission> admission = admissionRepository.findByReferenceNumber(message.getReferenceNumber());
            if(admission.isPresent()){
                Adjournment adjournment = new Adjournment();
                adjournment.setUuid(UUID.randomUUID());
                adjournment.setCaseReference(message.getAdjournmentData().getCaseReference());
                adjournment.setOrder(message.getAdjournmentData().getOrder());
                adjournment.setStageDate(message.getAdjournmentData().getStageDate());
                adjournment.setCaseStageName(message.getAdjournmentData().getNextStage());
                adjournment.setCreatedBy("SYSTEM");
                adjournmentRepository.save(adjournment);
                govesbProducer.sendCaseUpdateDetails(adjournment);

                log.info("Updated adjournments status for referenceNumber={}", message.getReferenceNumber());
            } else {
                log.warn("adjournments not found for referenceNumber={}", message.getReferenceNumber());
            }
        } catch (Exception e) {
            log.error("Failed to process Kafka message", e);
        }
    }
}
