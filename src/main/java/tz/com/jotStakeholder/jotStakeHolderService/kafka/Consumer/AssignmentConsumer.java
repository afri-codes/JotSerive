package tz.com.jotStakeholder.jotStakeHolderService.kafka.Consumer;


import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Civil;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.CivilAssignment;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.AdmissionRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.CivilAssignmentRepository;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.repository.CivilRepository;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.EcmsCallBacks.AssignmentCallbackDto;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.producers.GovesbProducer;

import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@AllArgsConstructor
public class AssignmentConsumer {

    private final AdmissionRepository admissionRepository;
    private final CivilAssignmentRepository civilAssignmentRepository;
    private final CivilRepository civilRepository;
    private final GovesbProducer govesbProducer;

    @KafkaListener(
            topics = "case-assignment-topic",
            groupId = "stakeholder-service-group",
            containerFactory = "kafkaAssignmentListenerContainerFactory" // make sure this is set
    )
    @Transactional
    public void consumeAssignmentCase(AssignmentCallbackDto message) {

        try {
            log.info("Received assigned case: referenceNumber={}",
                    message.getReferenceNumber()
            );
            if (message.getAssignmentData() == null) {
                log.warn("Assignment message has no assignmentData, skipping. referenceNumber={}", message.getReferenceNumber());
                return;
            }
            Optional<Admission> admission = admissionRepository.findByReferenceNumber(message.getReferenceNumber());

            if(admission.isPresent()){
                Optional<Civil> civil = civilRepository.findByAdmissionId(admission.get().getId());
                if (civil.isEmpty()) {
                    log.warn("Civil case not found for admissionId={}, referenceNumber={}",
                            admission.get().getId(), message.getReferenceNumber());
                    return;
                }

                CivilAssignment civilAssignment = new CivilAssignment();
                civilAssignment.setUuid(UUID.randomUUID());
                civilAssignment.setAssignmentDate(message.getAssignmentData().getAssignmentDate());
                civilAssignment.setCivilId(civil.get().getId());
                civilAssignment.setCaseReference(message.getAssignmentData().getCaseReference());
                civilAssignment.setAssignedBy(message.getAssignmentData().getAssignedBy());
                civilAssignment.setActive(true);
                civilAssignment.setStatus(true);
                civilAssignment.setChangeRequest(message.getAssignmentData().getChangeRequest());
                civilAssignment.setMode(message.getAssignmentData().getMode());
                civilAssignment.setSeniorityId(message.getAssignmentData().getSeniorityId());
                civilAssignment.setProfileId(message.getAssignmentData().getProfileId());
                civilAssignment.setCreatedBy("SYSTEM");
                civilAssignment.setReason(message.getAssignmentData().getReason());
                civilAssignment.setAssignedName("Hon." + message.getProfileName());
                civilAssignmentRepository.save(civilAssignment);

//                AssignmentDto assignmentDto = new AssignmentDto(
//                        "Hon",
//                        message.getProfileName(),
//                        message.getAssignmentData().getAssignmentDate(),
//                        true
//                );
                govesbProducer.sendAssignmentDetailsHighCourt(message);
                log.info("Updated assignment status for referenceNumber={}", message.getReferenceNumber());
            } else {
                log.warn("assignment not found for referenceNumber={}", message.getReferenceNumber());
            }
        } catch (Exception e) {
            log.error("Failed to process Kafka message", e);
        }
    }
}
