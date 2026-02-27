package tz.com.jotStakeholder.jotStakeHolderService.GateWay.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.EventType;

@Component
@RequiredArgsConstructor
public class NoticeCreatedHandler implements OutboxEventHandler {
    private final GatewayService gatewayService;
    String pushNoticeUrl = "${gateway.push.notice.details.url}";

    @Override
    public EventType supports() {
        return EventType.NOTICE_CREATED;
    }

    @Override
    public boolean handle(String payload) {
        return gatewayService.post(pushNoticeUrl,payload,String.class);
    }
}
