package tz.com.jotStakeholder.jotStakeHolderService.GateWay.service;

import tz.com.jotStakeholder.jotStakeHolderService.config.enums.EventType;

public interface OutboxEventHandler {
    EventType supports();

    boolean handle(String payload);
}
