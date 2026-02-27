package tz.com.jotStakeholder.jotStakeHolderService.GateWay.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tz.com.jotStakeholder.jotStakeHolderService.GateWay.entity.OutboxEvent;

import java.util.List;

@Component
@RequiredArgsConstructor
public class OutboxEventProcessor {
    private final List<OutboxEventHandler> handlers;

    public boolean process(OutboxEvent event) {

        for (OutboxEventHandler handler : handlers) {
            if (handler.supports().name().equals(event.getEventType())) {
                return handler.handle(event.getPayload());
            }
        }

        throw new RuntimeException("No handler found for event type: " + event.getEventType());
    }
}
