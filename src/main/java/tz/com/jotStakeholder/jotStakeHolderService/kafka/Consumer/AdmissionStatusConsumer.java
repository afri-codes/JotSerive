package tz.com.jotStakeholder.jotStakeHolderService.kafka.Consumer;


import jakarta.transaction.Transactional;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Civil;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Remark;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.CivilRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.RemarkRepository;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.Labels;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.EcmsCallBacks.AdmissionStatusCallbackDto;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.producers.GovesbProducer;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
@Slf4j
@AllArgsConstructor
public class AdmissionStatusConsumer {

    private final AdmissionRepository admissionRepository;
    private final RemarkRepository remarkRepository;
    private final CivilRepository civilRepository;
    private final GovesbProducer govesbProducer;


    @KafkaListener(
            topics = "case-admitted-topic",
            groupId = "stakeholder-service-group",
            containerFactory = "kafkaListenerContainerFactory"
    )

    @Transactional
    public void consumeAdmittedCase(AdmissionStatusCallbackDto message) {

        log.info("Received admitted case: referenceNumber={}, caseReference={}, status={}, reason={}",
                message.getReferenceNumber(),
                message.getCaseReference(),
                message.getStatus(),
                message.getReason()
        );

        Admission admission = admissionRepository.findByReferenceNumber(message.getReferenceNumber()).orElse(null);

        if (admission == null) {
            log.warn("Admission not found for referenceNumber={}", message.getReferenceNumber());
            throw new JotException("Admission not found for referenceNumber=" + message.getReferenceNumber());
        }

        try {
            admission.setLabel(message.getStatus());
            admission.setCaseReference(message.getCaseReference() );
            admissionRepository.save(admission);

            if (Labels.REGISTERED.equals(message.getStatus())) {
                Civil civil = new Civil();
                civil.setUuid(UUID.randomUUID());
                civil.setFilingDate(LocalDate.now());
                civil.setAdmission(admission);
                civil.setCaseSubtypeId(admission.getCaseSubtypeId());
                civil.setCaseYear(admission.getAdmissionYear());
                civil.setCurrency(admission.getCurrency());
                civil.setCourtId(admission.getCourtId());
                civil.setDistrictId(admission.getDistrictId());
                civil.setFacts(admission.getFacts());
                civil.setFactsVerification(admission.getFactsVerification());
                civil.setPrayers(admission.getPrayers());
                civil.setSummary(admission.getSummary());
                civil.setUrgency(admission.getUrgency().toString());
                civil.setLabel(message.getStatus());
                civil.setValue(admission.getValue().toString());
                civil.setIsGovernment(true);
                civil.setReference(message.getCaseReference());
                civil.setCaseCode(message.getCaseCode());
                civil.setCaseNo(message.getCaseNo());
                civil.setCreatedAt(LocalDateTime.now());
                civil.setUpdatedAt(LocalDateTime.now());
                civil.setCreatedBy("SYSTEM");
                civilRepository.save(civil);

            }

            govesbProducer.sendAdmittedResponseDetails(message);
            Remark remark = new Remark();
            remark.setUuid(UUID.randomUUID());
            remark.setAdmission(admission);
            remark.setReason(message.getStatus().name());
            remark.setDate(LocalDate.now());
            remark.setCreatedBy("SYSTEM");
            remarkRepository.save(remark);

            log.info("Successfully processed admission {}", message.getReferenceNumber());

        } catch (Exception e) {
            log.error("Failed to process Kafka message {}", message.getReferenceNumber(), e);
            throw e;
        }
    }

}
