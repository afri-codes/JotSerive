package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FileResponse;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FiledDocumentsResponse;
import tz.com.jotStakeholder.jotStakeHolderService.Events.CivilPlaintFiledEvent;
import tz.com.jotStakeholder.jotStakeHolderService.Events.CivilPlaintFiledListener;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CivilPlaintDto;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.producers.CivilCaseFiledProducer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

@ExtendWith(MockitoExtension.class)
class CivilPlaintFiledListenerTest {

    @Mock
    private CivilCaseFiledProducer producer;

    @InjectMocks
    private CivilPlaintFiledListener listener;

    @Test
    void sendsThePlaintThenItsDocuments() {
        CivilPlaintDto plaint = new CivilPlaintDto();
        FiledDocumentsResponse documents = new FiledDocumentsResponse();
        documents.getFiles().add(new FileResponse("Plaint", "DOC-1", "/others/DOC-1.pdf", "DOC-1.pdf"));

        listener.onPlaintFiled(new CivilPlaintFiledEvent(plaint, documents));

        InOrder order = inOrder(producer);
        order.verify(producer).sendPlaintCase(plaint);
        order.verify(producer).sendAdmissionDocuments(documents);
    }

    @Test
    void skipsTheDocumentsMessageWhenThereAreNone() {
        listener.onPlaintFiled(new CivilPlaintFiledEvent(new CivilPlaintDto(), new FiledDocumentsResponse()));

        verify(producer, never()).sendAdmissionDocuments(any());
    }
}
