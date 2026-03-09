package tz.com.jotStakeholder.jotStakeHolderService.Efiling.service;


import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.validation.Valid;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Admission;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Documents;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.MemorandumAppeal;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.ReplySubmission;

public interface CaseEFilingService {

    Admission applicationCase(ApplicationDto applicationDto);

    Admission finalDecisionAppeal(@Valid AppealFinalDecisionDto applicationDto);

    Admission interlocutoryAppeal(@Valid AppealFinalDecisionDto applicationDto);

    ReplySubmission subsequentDocument(@Valid ReplySubmissionDto applicationDto) throws JsonProcessingException;

    Admission firstInstance(@Valid FistInstanceDto applicationDto);

    Admission appealTribunal(AppealTribunalDto applicationDto);

    Admission billOfCost(@Valid BillOfCostDto applicationDto);

    Admission plaintCase(PlaintDto applicationDto);

    Documents admissionDocument(DocumentDto documentDto);

    CaseDetailsDto caseDetails(String caseReference);

    MemorandumAppeal fileMemorandumAppeal(MemorandumAppealDto applicationDto);

    UserProfileDto userDetails(String nidaNumber);

}