package tz.com.jotStakeholder.jotStakeHolderService.Events;


import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.transaction.event.TransactionalEventListener;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.producers.CivilCaseFiledProducer;

@Component
@RequiredArgsConstructor
public class CivilAppealFiledListener {

    private final CivilCaseFiledProducer civilCaseFiledProducer;

    @TransactionalEventListener(
            phase = TransactionPhase.AFTER_COMMIT
    )
    public void onCivilAppealFiled(CivilAppealFiledEvent event) {
        civilCaseFiledProducer.sendAppealCase(event.appealCaseDto());
        if (event.filedDocuments() != null && !event.filedDocuments().getFiles().isEmpty()) {
            civilCaseFiledProducer.sendAdmissionDocuments(event.filedDocuments());
        }
    }
}
