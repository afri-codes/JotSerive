package tz.com.jotStakeholder.jotStakeHolderService.Events;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.producers.CivilCaseFiledProducer;

@Component
@RequiredArgsConstructor
public class CivilApplicationFiledListener {

    private final CivilCaseFiledProducer civilCaseFiledProducer;

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void onCivilApplicationFiled(CivilApplicationFiledEvent event) {
        civilCaseFiledProducer.sendApplicationCase(event.civilPlaintDto());
    }
}
