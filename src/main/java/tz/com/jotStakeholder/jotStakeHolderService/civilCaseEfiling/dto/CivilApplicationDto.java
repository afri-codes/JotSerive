package tz.com.jotStakeholder.jotStakeHolderService.civilCaseEfiling.dto;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto.CaseExemptionDto;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class CivilApplicationDto {

    @NotNull
    private String caseReference;

    @NotNull
    private String enablingLaw;

    @NotNull
    private String oathParticular;

    private CaseAdmissionDto admission;

    private List<CaseComplainantDto> complainant;

    private List<CaseRespondentDto> respondent;

    private CaseExemptionDto caseExemption;

    private List<CaseLegalPractitionerDto> legalPractitioner;

    CaseExistingComplainantsDto existingComplainants;

    CaseExistingRespondentsDto existingRespondents;



}
