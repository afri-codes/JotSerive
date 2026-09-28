package tz.com.jotStakeholder.jotStakeHolderService.kafka.producers;

import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Adjournment;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Decision;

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
}

