package tz.com.jotStakeholder.jotStakeHolderService.Efiling.service;


import com.fasterxml.jackson.core.JsonProcessingException;
import jakarta.validation.Valid;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.*;

public interface CaseEFilingService {

    Admission applicationCase(ApplicationDto applicationDto);

    String civilApplication(String esbBody) throws Exception;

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

    AppealNotice coaApplicationCase(@Valid CoaApplicationDto applicationDto);

    String fileSubsequentDocument(@Valid String esbBody) throws Exception;

    String getCaseDetails(String esbBody) throws Exception;

    String fileCoaMemorandumAppeal(@Valid String esbBody) throws Exception;

    ReplySubmission coaCivilSubsequentDocument(@Valid CoaReplySubmissionDto dto);

    String coaCivilSubsequentDocuments(@Valid String esbBody) throws Exception;

    String getProbateCaseEstateByReference(@Valid String esbBody) throws Exception;

    String coaEsbApplicationCase(@Valid String esbBody) throws Exception;

    String getCoaCaseDetails(String esbBody) throws Exception;
}