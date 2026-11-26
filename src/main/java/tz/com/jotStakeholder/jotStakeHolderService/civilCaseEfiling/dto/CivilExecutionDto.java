package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.BillCostDto;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.entity.Civil;
import tz.com.jotStakeholder.jotStakeHolderService.config.validationsFiles.annotations.LookExist;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CivilExecutionDto {

    @NotNull
    @LookExist(entity = Civil.class,
            message = "Case Reference not found")
    private String caseReference;

    @NotNull
    private String enablingLaw;

    @NotNull
    private String facts;

    @NotNull
    private String particularsOfExecution;

    @NotNull
    private String verification;

    @NotNull
    private String oathParticular;

    List<ExecutionDto> execution;

    private CaseAdmissionDto admission;

    private List<CaseComplainantDto> complainant;

    private List<CaseRespondentDto> respondent;

    private CaseExemptionDto caseExemption;

    private List<CaseLegalPractitionerDto> legalPractitioner;

    CaseExistingComplainantsDto existingComplainants;

    CaseExistingRespondentsDto existingRespondents;

}
