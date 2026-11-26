package tz.com.jotStakeholder.jotStakeHolderService.kafka.producers;


import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FiledDocumentsResponse;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FiledReplyDocumentsResponse;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.*;
import tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto.*;

@Service
@Slf4j
@AllArgsConstructor
public class CivilCaseFiledProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendBillOfCostCase(CaseBillOfCostDto applicationDto) {
        kafkaTemplate.send("case-bill-cost-topic",applicationDto.getAdmission().getReferenceNo(), applicationDto);
    }

    public void sendAppealTribunalCase(AppealTribunalDto appealTribunalDto) {
        kafkaTemplate.send("case-appeal-tribunal-topic",appealTribunalDto.getAdmission().getReferenceNumber(), appealTribunalDto);
    }

    public void sendFirstInstanceCase(FistInstanceDto firstInstanceDto) {
        kafkaTemplate.send("case-first-instance-topic",firstInstanceDto.getAdmission().getReferenceNumber(), firstInstanceDto);

    }

    public void sendSubsequentSocument(FiledReplyDocumentsResponse replySubmissionDto) {
        kafkaTemplate.send("case-subsequent-topic", replySubmissionDto);

    }

    public void sendAppealCase(AppealCaseDto appealFinalDecisionDto) {
        kafkaTemplate.send("case-appeal-topic",appealFinalDecisionDto.getAdmission().getReferenceNo(), appealFinalDecisionDto);
    }

    public void sendApplicationCase(CivilApplicationDto applicationDto) {
        kafkaTemplate.send("case-application-topic",applicationDto.getAdmission().getReferenceNo() , applicationDto);
    }

    public void sendPlaintCase(CivilPlaintDto applicationDto) {
        kafkaTemplate.send("case-plaint-topic",applicationDto.getAdmission().getReferenceNo(), applicationDto);

    }


    public void sendCivilExecutionCase(CivilExecutionDto civilExecutionDto) {
        kafkaTemplate.send("case-execution-topic",civilExecutionDto.getAdmission().getReferenceNo(), civilExecutionDto);

    }

    public void sendAppealInterlocutoryCases(AppealFinalDecisionDto applicationDto) {
        kafkaTemplate.send("case-appeal-interlocutory-topic",applicationDto.getAdmission().getReferenceNumber(), applicationDto);
    }


    public void sendAdmissionDocuments(FiledDocumentsResponse fileResponse) {
        kafkaTemplate.send("admission-documents-topic", fileResponse);
    }

    public void sendMemorandumAppealDocuments(FiledDocumentsResponse fileResponse) {
        kafkaTemplate.send("memorandum-appeal-documents-topic", fileResponse);
    }

    public void sendFiledMemorandumDetails(MemorandumAppealDto memorandumAppealDto) {
        kafkaTemplate.send("memorandum-filed-details", memorandumAppealDto);
    }
}
