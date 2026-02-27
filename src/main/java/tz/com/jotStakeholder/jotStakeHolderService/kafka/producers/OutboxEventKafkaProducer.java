package tz.com.jotStakeholder.jotStakeHolderService.kafka.producers;

import lombok.AllArgsConstructor;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tz.com.jotStakeholder.jotStakeHolderService.GateWay.entity.OutboxEvent;

@Service
@AllArgsConstructor
@Slf4j
public class OutboxEventKafkaProducer {
    private final KafkaTemplate<String, Object> kafkaTemplate;

    private static final String TOPIC = "outbox-gateway-events";

    public void pushEvent(OutboxEvent event) {
        try {
            kafkaTemplate.send(TOPIC, event);
            log.info("Outbox event sent to Kafka: {}", event.getId());
        } catch (Exception e) {
            log.error("Failed to send outbox event to Kafka", e);
        }
    }
}
