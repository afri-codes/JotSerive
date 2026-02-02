package tz.com.jotStakeholder.jotStakeHolderService.Events;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.ApplicationDto;

@Service
public class AdmissionEventPublisher {

    @Autowired
//    private KafkaTemplate<String, AdmissionEvent> kafkaTemplate;

    private static final String TOPIC = "admissions";

    public void publish(ApplicationDto applicationDto) {

        AdmissionEvent event = new AdmissionEvent();
        event.setAdmission(applicationDto.getAdmission());
        event.setComplainants(applicationDto.getComplainant());
        event.setRespondents(applicationDto.getRespondent());
        event.setLegalPractitioners(applicationDto.getLegalPractitioner());

//        kafkaTemplate.send(TOPIC, event);
    }
}
