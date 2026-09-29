package tz.com.jotStakeholder.jotStakeHolderService.Efiling.controllers;

import com.fasterxml.jackson.core.JsonProcessingException;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.kafka.common.protocol.types.Field;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.*;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.service.AdmissionService;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.service.CaseEFilingService;
import tz.com.jotStakeholder.jotStakeHolderService.config.enums.ResponseEnum;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.ApiResponseUtil;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.CustomApiResponse;
import tz.com.jotStakeholder.jotStakeHolderService.config.responses.JotException;

import java.util.HashMap;
import java.util.Map;

@RequiredArgsConstructor
@RestController
@Slf4j
@RequestMapping("/api/case")
public class CaseFileController {

    private final CaseEFilingService caseEFilingService;
    private final ApiResponseUtil apiResponseUtil;
    private final AdmissionService admissionService;


    @Operation(summary = "Get case details by reference")
    @GetMapping("/get-case-details/{caseReference}")
    public ResponseEntity<?> civilCaseDetails(@PathVariable String caseReference) {
        var caseDetails = caseEFilingService.caseDetails(caseReference);
        return apiResponseUtil.getResponse(null, caseDetails, "Case Details Retrieved Successfully", ResponseEnum.SUCCESS);
    }

    @Operation(summary = "Get case details by reference via esb")
    @PostMapping("/details")
    public String getCivilCaseDetails(@PathVariable String esbBody) throws Exception {
        return caseEFilingService.getCaseDetails(esbBody);
    }


    @Operation(summary = "Get user details by nida number")
    @GetMapping("/get-user-details/{nidaNumber}")
    public ResponseEntity<?> UserDetails(@PathVariable String nidaNumber) {
        var userDetails = caseEFilingService.userDetails(nidaNumber);
        return apiResponseUtil.getResponse(null, userDetails, "User Details Retrieved Successfully", ResponseEnum.SUCCESS);
    }

    @Operation(summary = "File civil Plaint")
    @PostMapping("/civil-plaint")
    public CustomApiResponse civilPlaint(@Valid @RequestBody PlaintDto applicationDto) {
        var civilPlaint = caseEFilingService.plaintCase(applicationDto);
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("CaseCode", civilPlaint.getUuid());
        return CustomApiResponse.ok(" Case filed successfully Please Upload Documents", responseData);
    }

    @Operation(summary = "File attached civil Application")
    @PostMapping("/attached-application")
    public CustomApiResponse civilAttachedApplication(@Valid @RequestBody ApplicationDto applicationDto) {
        var applicationCase = caseEFilingService.applicationCase(applicationDto);
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("CaseCode", applicationCase.getUuid());
        return CustomApiResponse.ok(" Case filed successfully Please Upload Documents", responseData);
    }

    @Operation(summary = "File CoA Civil Application")
    @PostMapping("/coa/attached-application")
    public CustomApiResponse coaCivilAttachedApplication(@Valid @RequestBody CoaApplicationDto applicationDto) {
        var applicationCase = caseEFilingService.coaApplicationCase(applicationDto);
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("CaseCode", applicationCase.getUuid());
        return CustomApiResponse.ok(" Case filed successfully Please Upload Documents", responseData);
    }

    @Operation(summary = "File civil Application via esb")
    @PostMapping("/civil-application")
    public String civilApplication(@Valid @RequestBody String esbBody) throws Exception {
        return caseEFilingService.civilApplication(esbBody);
    }

    @Operation(summary = "File civil Appeal against final decision")
    @PostMapping("/civil-appeal-final-decision")
    public CustomApiResponse finalDecisionAppeal(@Valid @RequestBody AppealFinalDecisionDto applicationDto) {
        var finalDecisionAppeal = caseEFilingService.finalDecisionAppeal(applicationDto);
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("CaseCode", finalDecisionAppeal.getUuid());
        return CustomApiResponse.ok(" Case filed successfully", responseData);
    }


    @Operation(summary = "File civil Appeal against Interlocutory decision")
    @PostMapping("/civil-appeal-interlocutory-decision")
    public CustomApiResponse interlocutoryAppeal(@Valid @RequestBody AppealFinalDecisionDto applicationDto) {
        var interlocutoryAppeal = caseEFilingService.interlocutoryAppeal(applicationDto);
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("CaseCode", interlocutoryAppeal.getUuid());
        return CustomApiResponse.ok(" Case filed successfully", responseData);
    }


    @Operation(summary = "File Bill of Costs")
    @PostMapping("/civil-bill-of-costs")
    public CustomApiResponse civilBillOfCost(@Valid @RequestBody BillOfCostDto applicationDto) {
        var billOfCost = caseEFilingService.billOfCost(applicationDto);
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("CaseCode", billOfCost.getUuid());
        return CustomApiResponse.ok(" Case filed successfully", responseData);
    }

    @Operation(summary = "File Appeal Tribunal")
    @PostMapping("/civil-appeal-tribunal")
    public CustomApiResponse civilAppealTribunal(@Valid @RequestBody AppealTribunalDto applicationDto) {
        var appealTribunal = caseEFilingService.appealTribunal(applicationDto);
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("CaseCode", appealTribunal.getUuid());
        return CustomApiResponse.ok(" Case filed successfully", responseData);
    }


    @Operation(summary = "File First Instance")
    @PostMapping("/civil-first-instance")
    public CustomApiResponse civilFirstInstance(@Valid @RequestBody FistInstanceDto applicationDto) {
        var firstInstance = caseEFilingService.firstInstance(applicationDto);
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("CaseCode", firstInstance.getUuid());
        return CustomApiResponse.ok(" Case filed successfully", responseData);
    }

    @Operation(summary = "File Subsequent Document")
    @PostMapping("/civil-subsequent-document")
    public CustomApiResponse subsequentDocument(@Valid @RequestBody ReplySubmissionDto replySubmissionDto) throws JsonProcessingException {
        caseEFilingService.subsequentDocument(replySubmissionDto);
        Map<String, Object> responseData = new HashMap<>();
        return CustomApiResponse.ok("Subsequent Document successfully", responseData);
    }

    @Operation(summary = "File CoA Subsequent Document")
    @PostMapping("/coa/civil-subsequent-document")
    public CustomApiResponse coaCivilSubsequentDocument(@Valid @RequestBody CoaReplySubmissionDto replySubmissionDto) throws JsonProcessingException {
        caseEFilingService.coaCivilSubsequentDocument(replySubmissionDto);
        Map<String, Object> responseData = new HashMap<>();
        return CustomApiResponse.ok("Subsequent Document for coa successfully", responseData);
    }

    @Operation(summary = "File CoA Subsequent Document via esb")
    @PostMapping("/coa/civil-subsequent-documents")
    public String coaCivilSubsequentDocuments(@Valid @RequestBody String esbBody) throws Exception {
        return caseEFilingService.coaCivilSubsequentDocuments(esbBody);
    }

    @Operation(summary = "File Civil Subsequent Document")
    @PostMapping("/file/civil-subsequent-document")
    public String fileSubsequentDocument(@Valid @RequestBody String esbBody) {
        try {
            return caseEFilingService.fileSubsequentDocument(esbBody);
        } catch (Exception e) {
            throw new JotException(e.getMessage());
        }
    }


    @Operation(summary = "File Admission Document")
    @PostMapping("/admission-document")
    public CustomApiResponse admissionDocument(@Valid @RequestBody DocumentDto documentDto) {
        var admissionDocument = caseEFilingService.admissionDocument(documentDto);
        Map<String, Object> responseData = new HashMap<>();
        return CustomApiResponse.ok(" Documents filed successfully", responseData);
    }

    @Operation(summary = "File Memorandum Of Appeal via esb")
    @PostMapping("/coa/civil-file-memorandum")
    public String fileCoaMemorandumDetails(@Valid @RequestBody String esbBody) throws Exception {
        return caseEFilingService.fileCoaMemorandumAppeal(esbBody);
    }

    @Operation(summary = "File Memorandum Of Appeal")
    @PostMapping("/civil-file-memorandum")
    public CustomApiResponse fileMemorandumDetails(@Valid @RequestBody MemorandumAppealDto memorandumAppealDto) {
        caseEFilingService.fileMemorandumAppeal(memorandumAppealDto);
        Map<String, Object> responseData = new HashMap<>();
        return CustomApiResponse.ok(" Memorandum filed successfully", responseData);
    }

    @Operation(summary = "Push CaseSub Type")
    @PostMapping("/push-casesub-type")
    public CustomApiResponse pushCaseSubType() throws Exception {
        String response = admissionService.pushAllCaseSubtypes();
        Map<String, Object> responseData = new HashMap<>();
        responseData.put("gatewayResponse", response);
        return CustomApiResponse.ok(
                "Push case subtypes completed successfully",
                responseData
        );
    }

    @Operation(summary = "Get administrator estate of the deceased by case reference via esb")
    @PostMapping("/probate-administartor-estate")
    public String getProbateCaseEstate(@Valid @RequestBody String esbBody) throws Exception {
        return caseEFilingService.getProbateCaseEstateByReference(esbBody);
    }

    @Operation(summary = "File CoA Civil Application via esb")
    @PostMapping("/coa/civil-application")
    public String coaCivilAttachedApplication(@Valid @RequestBody String esbBody) throws Exception {
        return caseEFilingService.coaEsbApplicationCase(esbBody);
    }

    @Operation(summary = "Get case details by appeal reference via esb")
    @PostMapping("/coa/civil/details")
    public String getCoaCivilCaseDetails(@PathVariable String esbBody) throws Exception {
        return caseEFilingService.getCoaCaseDetails(esbBody);
    }
}