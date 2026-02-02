package tz.com.jotStakeholder.jotStakeHolderService.Events;


import lombok.RequiredArgsConstructor;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Component;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.ApplicationDto;

@Component
@RequiredArgsConstructor
public class CaseAdmissionEventPublisher {

    private final ApplicationEventPublisher publisher;

    public void publishAdmissionCreated(String admissionId, ApplicationDto applicationDto
    ) {
        publisher.publishEvent(new CaseAdmissionCreatedEvent(admissionId,applicationDto));
    }
}
