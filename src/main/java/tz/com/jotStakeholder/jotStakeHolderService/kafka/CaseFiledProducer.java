package tz.com.jotStakeholder.jotStakeHolderService.kafka;


import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import tz.com.jotStakeholder.jotStakeHolderService.DocumentManagement.dto.FileResponse;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.*;

@Service
@Slf4j
@AllArgsConstructor
public class CaseFiledProducer {

    private final KafkaTemplate<String, Object> kafkaTemplate;

    public void sendBillOfCostCase(BillOfCostDto applicationDto) {
        kafkaTemplate.send("case-bill-cost-topic", applicationDto);
    }

    public void sendAppealTribunalCase(AppealTribunalDto appealTribunalDto) {
        kafkaTemplate.send("case-appeal-tribunal-topic", appealTribunalDto);
    }

    public void sendFirstInstanceCase(FistInstanceDto firstInstanceDto) {
        kafkaTemplate.send("case-first-instance-topic", firstInstanceDto);

    }

    public void sendSubsequentSocument(ReplySubmissionDto replySubmissionDto) {
        kafkaTemplate.send("case-subsequent-topic", replySubmissionDto);

    }

    public void sendAppealCase(AppealFinalDecisionDto appealFinalDecisionDto) {
        kafkaTemplate.send("case-appeal-topic", appealFinalDecisionDto);
    }

    public void sendApplicationCase(ApplicationDto applicationDto) {
        kafkaTemplate.send("case-application-topic", applicationDto);
    }

    public void sendPlaintCase(PlaintDto applicationDto) {
        kafkaTemplate.send("case-plaint-topic", applicationDto);

    }

    public void sendAppealInterlocutoryCases(AppealFinalDecisionDto applicationDto) {
        kafkaTemplate.send("case-appeal-interlocutory-topic", applicationDto);
    }


    public void sendAdmissionDocuments(FileResponse fileResponse) {
        kafkaTemplate.send("admission-documents-topic", fileResponse);
    }
}
