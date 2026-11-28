package tz.com.jotStakeholder.jotStakeHolderService.kafka.producers;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Adjournment;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Decision;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.dto.AssignmentAckDto;
import tz.com.jotStakeholder.jotStakeHolderService.config.GovEsb.dto.AssignmentDto;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.EcmsCallBacks.AdmissionStatusCallbackDto;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.EcmsCallBacks.AppealNoticeCallbackDto;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.EcmsCallBacks.AssignmentCallbackDto;

@Service
@Slf4j
@AllArgsConstructor
public class GovesbProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendCaseUpdateDetails(Adjournment payload){
        kafkaTemplate.send("govesb-push-update-topic",payload);
    }

    public void sendCaseDecisionDetails(Decision payload){
        kafkaTemplate.send("govesb-push-decision-proceeding-topic", payload);
    }

    public void sendCoaNoticeDetails(AppealNoticeCallbackDto payload){
        kafkaTemplate.send("govesb-coa-push-notice-details-topic", payload);
    }

    public void sendCoaCaseUpdateDetails(Adjournment payload){
        kafkaTemplate.send("govesb-coa-push-update-details-topic", payload);
    }

    public void sendCoaCaseDecisionDetails(Decision payload){
        kafkaTemplate.send("govesb-coa-push-decision-details-topic", payload);
    }

    public void sendAdmittedResponseDetails(AdmissionStatusCallbackDto payload){
        kafkaTemplate.send("govesb-push-hight-court-admitted-response-topic", payload);
    }

    public void sendAssignmentDetailsHighCourt(AssignmentCallbackDto payload){
        log.info("Sending assignment details to govesb-push-hight-court-assignment-topic for referenceNumber={}", payload.getReferenceNumber());
        kafkaTemplate.send("govesb-push-hight-court-assignment-topic", payload);
    }
}

