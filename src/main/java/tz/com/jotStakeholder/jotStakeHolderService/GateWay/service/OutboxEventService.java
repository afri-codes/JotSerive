package tz.com.jotStakeholder.jotStakeHolderService.GateWay.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import tz.com.jotStakeholder.jotStakeHolderService.GateWay.entity.OutboxEvent;
import tz.com.jotStakeholder.jotStakeHolderService.GateWay.repository.OutboxEventRepository;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.EventType;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.producers.OutboxEventKafkaProducer;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxEventService {
    private final OutboxEventRepository outboxRepository;
    private final OutboxEventKafkaProducer outboxEventKafkaProducer;
    private final ObjectMapper objectMapper;

    /**
     * Generic method to create and save an outbox event
     * @param eventType The type of event (e.g., NOTICE_CREATED, MEMORANDUM)
     * @param payloadObject The payload object to serialize as JSON
     */
    public void pushEvent(EventType eventType, Object payloadObject) {
        try {
            OutboxEvent event = new OutboxEvent();
            event.setEventType(EventType.valueOf(eventType.name()));
            event.setPayload(objectMapper.writeValueAsString(payloadObject));
            event.setStatus("NEW");
            event.setRetryCount(0);
            outboxRepository.save(event);

            // Immediately push to Kafka
            outboxEventKafkaProducer.pushEvent(event);
        } catch (Exception e) {
            // Optional: log the error
            log.error("Failed to push outbox event: " + eventType, e);
        }
    }
}
