package tz.com.jotStakeholder.jotStakeHolderService.kafka.Consumer;


import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Remark;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.RemarkRepository;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.EcmsCallBacks.SubsequentStatusCallbackDto;

import java.time.LocalDate;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@AllArgsConstructor
public class SubsequentStatusConsumer {

    private final AdmissionRepository admissionRepository;
    private final RemarkRepository remarkRepository;

    @KafkaListener(
            topics = "subsequent-admission-topic",
            groupId = "stakeholder-service-group",
            containerFactory = "kafkaSubsequentListenerContainerFactory" // make sure this is set
    )
    @Transactional
    public void consumeSubsequentCase(SubsequentStatusCallbackDto message) {
        try {
            log.info("Received subsequent admission status: referenceNumber={}, caseReference={}, status={}, reason={}",
                    message.getReferenceNumber(),
                    message.getCaseReference(),
                    message.getStatus(),
                    message.getReason()
            );
            Optional<Admission> admission = admissionRepository.findByReferenceNumber(message.getReferenceNumber());
            if(admission.isPresent()){
                Admission existingAdmission = admission.get();
                existingAdmission.setLabel(message.getStatus());
                existingAdmission.setCaseReference(message.getCaseReference());
                admissionRepository.save(existingAdmission);

                Remark remark = new Remark();
                remark.setUuid(UUID.randomUUID());
                remark.setAdmission(existingAdmission);
                remark.setReason(String.valueOf(message.getStatus()));
                remark.setDate(LocalDate.now());
                remark.setCreatedBy("SYSTEM");
                remarkRepository.save(remark);
                log.info("Updated admission status for referenceNumber={}", message.getReferenceNumber());
            } else {
                log.warn("Admission not found for referenceNumber={}", message.getReferenceNumber());
            }
        } catch (Exception e) {
            log.error("Failed to process Kafka message", e);
        }
    }
}
