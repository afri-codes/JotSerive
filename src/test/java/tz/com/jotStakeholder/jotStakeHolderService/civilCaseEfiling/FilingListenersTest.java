package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FileResponse;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FiledDocumentsResponse;
import tz.com.jotStakeholder.jotStakeHolderService.Events.CivilAppealFiledEvent;
import tz.com.jotStakeholder.jotStakeHolderService.Events.CivilAppealFiledListener;
import tz.com.jotStakeholder.jotStakeHolderService.Events.CivilApplicationFiledEvent;
import tz.com.jotStakeholder.jotStakeHolderService.Events.CivilApplicationFiledListener;
import tz.com.jotStakeholder.jotStakeHolderService.Events.CivilBillOfCostFiledEvent;
import tz.com.jotStakeholder.jotStakeHolderService.Events.CivilBillOfCostFiledListener;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.AppealCaseDto;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CaseBillOfCostDto;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.CivilApplicationDto;
import tz.com.jotStakeholder.jotStakeHolderService.kafka.producers.CivilCaseFiledProducer;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;

/** Each filing listener sends the filing first, then its documents (only when there are any). */
@ExtendWith(MockitoExtension.class)
class FilingListenersTest {

    @Mock
    private CivilCaseFiledProducer producer;

    private static FiledDocumentsResponse documents() {
        FiledDocumentsResponse documents = new FiledDocumentsResponse();
        documents.getFiles().add(new FileResponse("Grounds", "DOC-1", "/others/DOC-1.pdf", "DOC-1.pdf"));
        return documents;
    }

    @Test
    void applicationThenDocuments() {
        CivilApplicationDto dto = new CivilApplicationDto();
        FiledDocumentsResponse docs = documents();

        new CivilApplicationFiledListener(producer).onCivilApplicationFiled(new CivilApplicationFiledEvent(dto, docs));

        InOrder order = inOrder(producer);
        order.verify(producer).sendApplicationCase(dto);
        order.verify(producer).sendAdmissionDocuments(docs);
    }

    @Test
    void appealThenDocuments() {
        AppealCaseDto dto = new AppealCaseDto();
        FiledDocumentsResponse docs = documents();

        new CivilAppealFiledListener(producer).onCivilAppealFiled(new CivilAppealFiledEvent(dto, docs));

        InOrder order = inOrder(producer);
        order.verify(producer).sendAppealCase(dto);
        order.verify(producer).sendAdmissionDocuments(docs);
    }

    @Test
    void billOfCostThenDocuments() {
        CaseBillOfCostDto dto = new CaseBillOfCostDto();
        FiledDocumentsResponse docs = documents();

        new CivilBillOfCostFiledListener(producer).onBillOfCostFiled(new CivilBillOfCostFiledEvent(dto, docs));

        InOrder order = inOrder(producer);
        order.verify(producer).sendBillOfCostCase(dto);
        order.verify(producer).sendAdmissionDocuments(docs);
    }

    @Test
    void noDocumentsMessageWhenEmpty() {
        new CivilAppealFiledListener(producer)
                .onCivilAppealFiled(new CivilAppealFiledEvent(new AppealCaseDto(), new FiledDocumentsResponse()));

        verify(producer, never()).sendAdmissionDocuments(any());
    }
}
