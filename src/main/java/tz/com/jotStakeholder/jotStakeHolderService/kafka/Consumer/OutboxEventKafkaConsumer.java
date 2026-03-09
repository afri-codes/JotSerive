package tz.com.jotStakeholder.jotStakeHolderService.kafka.Consumer;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tz.com.jotStakeholder.jotStakeHolderService.GateWay.entity.OutboxEvent;
import tz.com.jotStakeholder.jotStakeHolderService.GateWay.repository.OutboxEventRepository;
import tz.com.jotStakeholder.jotStakeHolderService.GateWay.service.OutboxEventProcessor;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.OutBoxStatus;

@Service
@RequiredArgsConstructor
@Slf4j
public class OutboxEventKafkaConsumer {
    private final OutboxEventRepository repository;
    private final OutboxEventProcessor processor;

    @KafkaListener(topics = "outbox-gateway-events", groupId = "outbox-group")
    @Transactional
    public void consumeEvent(OutboxEvent event) {
        try {
            boolean success = processor.process(event);
            if (success) {
                event.setStatus(OutBoxStatus.SENT.getDisplayName());
            } else {
                event.setStatus(OutBoxStatus.FAILED.getDisplayName());
                event.setRetryCount(event.getRetryCount() + 1);
                event.setErrorMessage("Processor returned false without exception");
            }
        } catch (Exception e) {
            event.setStatus(OutBoxStatus.FAILED.getDisplayName());
            event.setRetryCount(event.getRetryCount() + 1);
            event.setErrorMessage(e.getMessage());
            log.error("Failed to process outbox event: " + event.getId(), e);
        }finally {
            repository.save(event);
        }
    }
}
