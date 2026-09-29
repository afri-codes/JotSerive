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
import tz.com.jotStakeholder.jotStakeHolderService.kafka.EcmsCallBacks.AdjournmentCallbackDto;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.producers.GovesbProducer;

import java.util.Optional;
import java.util.UUID;


@Service
@Slf4j
@AllArgsConstructor
public class CoaAdjournmentConsumer {
    private final AdmissionRepository admissionRepository;
    private final AdjournmentRepository adjournmentRepository;
    private final GovesbProducer govesbProducer;


    @KafkaListener(
            topics = "coa-case-adjournments-topic",
            groupId = "stakeholder-service-group",
            containerFactory = "kafkaAdjournmentListenerContainerFactory"
    )
    @Transactional
    public void consumeAssignmentCase(AdjournmentCallbackDto message) {
        try {
            log.info("Received admitted case: referenceNumber={}, adjournmentData={}",
                    message.getReferenceNumber(),
                    message.getAdjournmentData()
            );
            Optional<Admission> admission = admissionRepository.findByReferenceNumber(message.getReferenceNumber());
            if(admission.isPresent()){
                Adjournment adjournment = new Adjournment();
                adjournment.setUuid(UUID.randomUUID());
                adjournment.setAppealReference(message.getAdjournmentData().getAppealReference());
                adjournment.setNoticeReference(message.getAdjournmentData().getNoticeReference());
                adjournment.setOrder(message.getAdjournmentData().getOrder());
                adjournment.setStageDate(message.getAdjournmentData().getStageDate());
                adjournment.setCaseStageName(message.getAdjournmentData().getNextStage());
                adjournment.setCreatedBy("SYSTEM");
                govesbProducer.sendCoaCaseUpdateDetails(adjournment);
                adjournmentRepository.save(adjournment);

                log.info("Updated coa adjournments status for referenceNumber={}", message.getReferenceNumber());
            } else {
                log.warn("Coa adjournments not found for referenceNumber={}", message.getReferenceNumber());
            }
        } catch (Exception e) {
            log.error("Failed to process Kafka message", e);
        }
    }
}
