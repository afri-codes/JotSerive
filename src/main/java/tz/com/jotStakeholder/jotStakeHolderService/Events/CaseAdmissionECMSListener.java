package tz.com.jotStakeholder.jotStakeHolderService.Events;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tz.com.jotStakeholder.jotStakeHolderService.Mapper.ECMSMapper;

@Component
@RequiredArgsConstructor
public class CaseAdmissionECMSListener {

    private final CaseECMSClient ecmsClient;

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void onAdmissionCreated(CaseAdmissionCreatedEvent event) {

        CaseECMSAdmissionDto dto =
                ECMSMapper.toDto(
                        event.admissionId(),
                        event.applicationDto()
                );

        ecmsClient.sendAdmission(dto);
    }
}
