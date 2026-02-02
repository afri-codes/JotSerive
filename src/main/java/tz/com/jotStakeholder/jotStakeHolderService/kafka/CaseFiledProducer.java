package tz.com.jotStakeholder.jotStakeHolderService.kafka;


import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.ApplicationDto;

@Service
@Slf4j
public class CaseFiledProducer {

    private final KafkaTemplate<String, ApplicationDto> kafkaTemplate;

    public CaseFiledProducer(KafkaTemplate<String, ApplicationDto> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void sendCase(ApplicationDto caseData) {
        kafkaTemplate.send("case-filed-topic", caseData);
    }

}
