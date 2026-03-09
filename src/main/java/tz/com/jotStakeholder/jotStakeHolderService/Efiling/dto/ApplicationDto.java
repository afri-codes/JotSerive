package tz.com.jotStakeholder.jotStakeHolderService.Efiling.dto;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class ApplicationDto {

    private String caseReference;
    private String enablingLaw;
    private String oathParticular;
//    private String appealCaseReference;
    private AdmissionDto admission;
    List<ComplainantDto> complainant;
    List<RespondentDto> respondent;
    private CaseExemptionDto caseExemption;
    List<LegalPractitionerDto> legalPractitioner;
    ExistingComplainantsDto existingComplainants;
    ExistingRespondentsDto existingRespondent;

}
